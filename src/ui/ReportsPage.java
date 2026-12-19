package ui;

import model.Fine;

import model.Rental;
import ui.Icons.Ic;
import ui.Ui.Btn;
import ui.Ui.Kind;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import util.Clock;

/** Simple reports dashboard with a CSV export. */
public class ReportsPage extends Page {

    private final StatCard rented = new StatCard(Ic.TICKET, Theme.PURPLE, "Total Movies Rented");
    private final StatCard revenue = new StatCard(Ic.CHART, Theme.BLUE, "Rental Revenue");
    private final StatCard collected = new StatCard(Ic.COIN, Theme.GREEN, "Fines Collected");
    private final StatCard pending = new StatCard(Ic.ALERT, Theme.AMBER, "Pending Fines");
    private final Bars topMovies = new Bars(Theme.PURPLE);
    private final Bars topMembers = new Bars(Theme.BLUE);
    private final Donut donut = new Donut();
    private final List<String[]> csvMovies = new ArrayList<>(), csvMembers = new ArrayList<>();

    public ReportsPage() {
        super("Reports", "A quick summary of rentals, popular titles, active members and fines.");
        Btn export = new Btn("Export CSV", Ic.DOWNLOAD, Kind.SECONDARY);
        export.addActionListener(e -> export());
        actions.add(export);

        Ui.ScrollPanel body = new Ui.ScrollPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JPanel stats = Ui.grid(230, 18, 4);
        stats.add(rented);
        stats.add(revenue);
        stats.add(collected);
        stats.add(pending);
        body.add(stats);
        body.add(javax.swing.Box.createVerticalStrut(14));

        JPanel row = Ui.grid(330, 18, 3);
        row.add(card("Most Rented Movies", "Top titles by number of rentals", topMovies));
        row.add(card("Most Active Members", "Members with the most rentals", topMembers));
        row.add(card("Rental Status", "Share of active, overdue and returned", donut));
        body.add(row);
        content.add(Ui.scroll(body), BorderLayout.CENTER);
    }

    private static JPanel card(String t, String s, JComponent c) {
        Ui.Card card = new Ui.Card(new BorderLayout(0, 12), 16);
        card.add(DashboardPage.sectionTitle(t, s), BorderLayout.NORTH);
        card.add(c, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void reload() {
        int total = 0;
        double rev = 0;
        Map<Integer, Integer> byMovie = new HashMap<>(), byMember = new HashMap<>();
        int active = 0, overdue = 0, done = 0;
        for (Rental r : App.rentals.getAll()) {
            total++;
            rev += r.getRentAmount();
            byMovie.merge(r.getMovieId(), 1, Integer::sum);
            byMember.merge(r.getMemberId(), 1, Integer::sum);
            if (!r.isIssued()) {
                done++;
            } else if (Fmt.isOverdue(r)) {
                overdue++;
            } else {
                active++;
            }
        }
        double c = 0, p = 0;
        for (Fine f : App.fines.getAll()) {
            if (f.isPaid()) {
                c += f.getAmount();
            } else {
                p += f.getAmount();
            }
        }
        rented.set(String.valueOf(total), "since the store opened");
        revenue.set(App.money(rev), "total rent charged");
        collected.set(App.money(c), "paid by members");
        pending.set(App.money(p), App.fines.getUnpaid().size() + " unpaid");

        csvMovies.clear();
        csvMembers.clear();
        List<String[]> mv = top(byMovie, true), mb = top(byMember, false);
        topMovies.set(mv);
        topMembers.set(mb);
        csvMovies.addAll(mv);
        csvMembers.addAll(mb);
        donut.set(active, overdue, done);
    }

    private List<String[]> top(Map<Integer, Integer> counts, boolean movies) {
        List<Map.Entry<Integer, Integer>> es = new ArrayList<>(counts.entrySet());
        es.sort((a, b) -> b.getValue() != a.getValue().intValue() ? b.getValue() - a.getValue() : a.getKey() - b.getKey());
        List<String[]> out = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : es) {
            if (out.size() == 5) {
                break;
            }
            out.add(new String[]{movies ? App.movieTitle(e.getKey()) : App.memberName(e.getKey()), String.valueOf(e.getValue())});
        }
        return out;
    }

    private void export() {
        FileDialog fd = new FileDialog(App.frame, "Save report", FileDialog.SAVE);
        fd.setFile("video-rental-report.csv");
        fd.setVisible(true);
        if (fd.getFile() == null) {
            return;
        }
        File f = new File(fd.getDirectory(), fd.getFile());
        try (PrintWriter w = new PrintWriter(f, StandardCharsets.UTF_8.name())) {
            w.println("Video Rental Store - report generated on " + Fmt.date(Clock.today()));
            w.println();
            w.println("Summary");
            w.println("Total movies," + App.movies.getAll().size());
            w.println("Registered members," + App.members.getAll().size());
            w.println("Total rentals," + App.rentals.getAll().size());
            w.println("Active rentals," + App.rentals.getActiveRentals().size());
            double c = 0, p = 0;
            for (Fine x : App.fines.getAll()) {
                if (x.isPaid()) {
                    c += x.getAmount();
                } else {
                    p += x.getAmount();
                }
            }
            w.println("Fines collected," + c);
            w.println("Pending fines," + p);
            w.println();
            w.println("Most rented movies,Rentals");
            for (String[] r : csvMovies) {
                w.println("\"" + r[0].replace("\"", "\"\"") + "\"," + r[1]);
            }
            w.println();
            w.println("Most active members,Rentals");
            for (String[] r : csvMembers) {
                w.println("\"" + r[0].replace("\"", "\"\"") + "\"," + r[1]);
            }
            Toasts.success("Report saved to " + f.getName());
        } catch (IOException e) {
            Toasts.error("Could not save the report: " + e.getMessage());
        }
    }

    /** Horizontal bar list. */
    private static final class Bars extends JComponent {
        private List<String[]> data = new ArrayList<>();
        private final Color color;

        Bars(Color c) {
            color = c;
            setPreferredSize(new Dimension(10, 5 * 50));
        }

        void set(List<String[]> d) {
            data = d;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int max = 1;
            for (String[] r : data) {
                max = Math.max(max, Integer.parseInt(r[1]));
            }
            int y = 4;
            for (String[] r : data) {
                int v = Integer.parseInt(r[1]);
                g.setFont(Theme.font(java.awt.Font.BOLD, 13.5f));
                g.setColor(Theme.TEXT);
                FontMetrics fm = g.getFontMetrics();
                String t = r[0];
                while (fm.stringWidth(t) > getWidth() - 70 && t.length() > 3) {
                    t = t.substring(0, t.length() - 2) + "…";
                }
                g.drawString(t, 2, y + 14);
                g.setColor(Theme.GOLD);
                String s = v + (v == 1 ? " rental" : " rentals");
                g.setFont(Theme.font(java.awt.Font.BOLD, 12.5f));
                fm = g.getFontMetrics();
                g.drawString(s, getWidth() - fm.stringWidth(s) - 2, y + 14);
                Ui.paintBar(g, 2, y + 22, getWidth() - 4, 8, (double) v / max, color);
                y += 50;
            }
            if (data.isEmpty()) {
                g.setColor(Theme.MUTED);
                g.drawString("No rentals yet", 2, 20);
            }
            g.dispose();
        }
    }

    /** Donut chart of rental status. */
    private static final class Donut extends JComponent {
        private int active, overdue, done;

        Donut() {
            setPreferredSize(new Dimension(10, 250));
        }

        void set(int a, int o, int d) {
            active = a;
            overdue = o;
            done = d;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int total = active + overdue + done;
            int size = Math.min(getHeight() - 70, Math.min(getWidth() - 20, 170));
            int cx = (getWidth() - size) / 2, cy = 4;
            g.setStroke(new java.awt.BasicStroke(22f, java.awt.BasicStroke.CAP_BUTT, java.awt.BasicStroke.JOIN_ROUND));
            g.setColor(Theme.alpha(Color.WHITE, 16));
            g.draw(new Arc2D.Double(cx + 11, cy + 11, size - 22, size - 22, 0, 360, Arc2D.OPEN));
            if (total > 0) {
                double start = 90;
                int[] vals = {active, overdue, done};
                Color[] cols = {Theme.BLUE, Theme.RED, Theme.GREEN};
                for (int i = 0; i < 3; i++) {
                    double ext = -360.0 * vals[i] / total;
                    if (vals[i] > 0) {
                        g.setColor(cols[i]);
                        g.draw(new Arc2D.Double(cx + 11, cy + 11, size - 22, size - 22, start, ext + (vals[i] == total ? 0 : 2), Arc2D.OPEN));
                    }
                    start += ext;
                }
            }
            g.setFont(Theme.font(java.awt.Font.BOLD, 30f));
            g.setColor(Theme.GOLD);
            FontMetrics fm = g.getFontMetrics();
            String t = String.valueOf(total);
            g.drawString(t, cx + (size - fm.stringWidth(t)) / 2, cy + size / 2 + 6);
            g.setFont(Theme.font(java.awt.Font.PLAIN, 12f));
            g.setColor(Theme.MUTED);
            fm = g.getFontMetrics();
            g.drawString("rentals", cx + (size - fm.stringWidth("rentals")) / 2, cy + size / 2 + 24);

            String[] names = {"Active", "Overdue", "Returned"};
            int[] vals = {active, overdue, done};
            Color[] cols = {Theme.BLUE, Theme.RED, Theme.GREEN};
            int lx = Math.max(4, (getWidth() - 3 * 92) / 2), ly = cy + size + 24;
            for (int i = 0; i < 3; i++) {
                g.setColor(cols[i]);
                g.fillOval(lx + i * 92, ly - 9, 10, 10);
                g.setColor(Theme.TEXT);
                g.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
                g.drawString(names[i] + " " + vals[i], lx + i * 92 + 15, ly);
            }
            g.dispose();
        }
    }
}
