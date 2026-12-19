package ui;

import model.Movie;
import model.Rental;
import ui.DataTable.Title;
import ui.Icons.Ic;

import java.awt.BorderLayout;
import java.awt.Color;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import util.Clock;

/** Overview: four statistic cards, recent rental activity and movie availability. */
public class DashboardPage extends Page {

    private final StatCard movies = new StatCard(Ic.FILM, Theme.PURPLE, "Total Movies");
    private final StatCard members = new StatCard(Ic.USERS, Theme.BLUE, "Registered Members");
    private final StatCard rentals = new StatCard(Ic.TICKET, Theme.CYAN, "Active Rentals");
    private final StatCard fines = new StatCard(Ic.COIN, Theme.AMBER, "Pending Fines");
    private final DataTable recent = new DataTable("Movie", "Member", "Rented", "Due", "Status");
    private final Availability availability = new Availability();

    public DashboardPage() {
        super("Welcome back, Admin", "");
        Ui.ScrollPanel body = new Ui.ScrollPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel stats = Ui.grid(230, 18, 4);
        stats.add(movies);
        stats.add(members);
        stats.add(rentals);
        stats.add(fines);
        body.add(stats);
        body.add(javax.swing.Box.createVerticalStrut(14));

        recent.setWeights(8, 5, 3, 3, 4);
        recent.setEmptyText("No rentals yet");
        Ui.Card recentCard = new Ui.Card(new BorderLayout(0, 10), 16);
        recentCard.add(sectionTitle("Recent Rental Activity", "Latest movies issued and returned"), BorderLayout.NORTH);
        recentCard.add(recent.fitPanel(), BorderLayout.CENTER);

        Ui.Card availCard = new Ui.Card(new BorderLayout(0, 10), 16);
        availCard.add(sectionTitle("Movie Availability", "Copies on the shelf right now"), BorderLayout.NORTH);
        availCard.add(availability, BorderLayout.CENTER);

        JPanel row = Ui.grid(470, 18, 2);
        row.add(recentCard);
        row.add(availCard);
        body.add(row);

        content.add(Ui.scroll(body), BorderLayout.CENTER);
    }

    static JComponent sectionTitle(String title, String sub) {
        JPanel p = Ui.transparent(new java.awt.GridLayout(2, 1, 0, 1));
        p.add(Ui.label(title, 16f, java.awt.Font.BOLD, Theme.TEXT));
        p.add(Ui.label(sub, 12.5f, java.awt.Font.PLAIN, Theme.MUTED));
        p.setBorder(new javax.swing.border.EmptyBorder(0, 4, 4, 0));
        return p;
    }

    @Override
    public void reload() {
        // subtitle with today's date
        ((javax.swing.JLabel) ((JPanel) ((JPanel) getComponent(0)).getComponent(0)).getComponent(1))
                .setText("Here's what is happening at your store today  •  " + Fmt.longDate(Clock.today()));

        int copies = 0;
        for (Movie m : App.movies.getAll()) {
            copies += m.getAvailableCopies();
        }
        int active = App.rentals.getActiveRentals().size();
        int overdue = App.rentals.getOverdueRentals().size();
        double pending = 0;
        int unpaid = App.fines.getUnpaid().size();
        for (model.Fine f : App.fines.getUnpaid()) {
            pending += f.getAmount();
        }
        int recentJoin = 0;
        for (model.Member m : App.members.getAll()) {
            if (ChronoUnit.DAYS.between(m.getJoinDate(), Clock.today()) <= 30) {
                recentJoin++;
            }
        }
        movies.set(String.valueOf(App.movies.getAll().size()), copies + " copies available now");
        members.set(String.valueOf(App.members.getAll().size()), recentJoin + " joined in the last 30 days");
        rentals.set(String.valueOf(active), overdue == 0 ? "No overdue rentals" : overdue + " overdue - needs attention");
        fines.set(App.money(pending), unpaid + (unpaid == 1 ? " unpaid fine" : " unpaid fines"));

        List<Rental> all = new ArrayList<>();
        for (Rental r : App.rentals.getAll()) {
            all.add(r);
        }
        List<Object[]> rows = new ArrayList<>();
        for (int i = all.size() - 1; i >= 0 && rows.size() < 6; i--) {
            Rental r = all.get(i);
            rows.add(new Object[]{new Title(App.movieTitle(r.getMovieId())), App.memberName(r.getMemberId()),
                    Fmt.shortDate(r.getRentDate()), Fmt.shortDate(r.getDueDate()), Fmt.status(r)});
        }
        recent.setRows(rows);
        recent.setPreferredScrollableViewportSize(new Dimension(10, 50 * Math.max(1, rows.size())));

        List<Movie> ms = new ArrayList<>();
        for (Movie m : App.movies.getAll()) {
            ms.add(m);
        }
        ms.sort((a, b) -> Double.compare((double) a.getAvailableCopies() / a.getTotalCopies(),
                (double) b.getAvailableCopies() / b.getTotalCopies()));
        availability.set(ms.size() > 7 ? ms.subList(0, 7) : ms);
        revalidate();
        repaint();
    }

    /** Progress-bar list of movies (lowest availability first). */
    private static final class Availability extends JComponent {
        private List<Movie> list = new ArrayList<>();

        Availability() {
            setPreferredSize(new Dimension(10, 7 * 44));
        }

        void set(List<Movie> l) {
            list = new ArrayList<>(l);
            setPreferredSize(new Dimension(10, Math.max(1, list.size()) * 44));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int y = 0;
            for (Movie m : list) {
                Color c = m.getAvailableCopies() == 0 ? Theme.RED
                        : m.getAvailableCopies() * 3 <= m.getTotalCopies() ? Theme.AMBER : Theme.GREEN;
                g.setFont(Theme.font(java.awt.Font.BOLD, 13.5f));
                g.setColor(Theme.TEXT);
                FontMetrics fm = g.getFontMetrics();
                String t = m.getTitle();
                int max = getWidth() - 120;
                while (fm.stringWidth(t) > max && t.length() > 3) {
                    t = t.substring(0, t.length() - 2) + "…";
                }
                g.drawString(t, 4, y + 17);
                String cnt = m.getAvailableCopies() + " / " + m.getTotalCopies() + " available";
                g.setFont(Theme.font(java.awt.Font.PLAIN, 12f));
                g.setColor(c);
                fm = g.getFontMetrics();
                g.drawString(cnt, getWidth() - fm.stringWidth(cnt) - 4, y + 17);
                Ui.paintBar(g, 4, y + 25, getWidth() - 8, 7,
                        (double) m.getAvailableCopies() / Math.max(1, m.getTotalCopies()), c);
                y += 44;
            }
            if (list.isEmpty()) {
                g.setColor(Theme.MUTED);
                g.drawString("No movies yet", 4, 20);
            }
            g.dispose();
        }
    }
}
