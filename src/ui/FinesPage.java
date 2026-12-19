package ui;

import model.Fine;
import model.Rental;
import ui.DataTable.Actions;
import ui.DataTable.Badge;
import ui.DataTable.Money;
import ui.DataTable.Title;
import ui.Icons.Ic;
import ui.Ui.Btn;
import ui.Ui.Kind;

import java.awt.BorderLayout;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Fine management: pending / collected totals, fine records and "Mark as Paid". */
public class FinesPage extends Page {

    private final StatCard pending = new StatCard(Ic.ALERT, Theme.AMBER, "Total Pending Fine");
    private final StatCard collected = new StatCard(Ic.COIN, Theme.GREEN, "Total Collected Fine");
    private final StatCard records = new StatCard(Ic.TICKET, Theme.BLUE, "Fine Records");
    private final Ui.Segmented filter = new Ui.Segmented("All", "Pending", "Paid");
    private final JLabel count = Ui.label("", 13f, java.awt.Font.BOLD, Theme.MUTED);
    private final DataTable table = new DataTable("ID", "Member", "Movie", "Overdue Days", "Fine Amount", "Payment Status", "Fine Date", "Actions");

    public FinesPage() {
        super("Fine Management", "Late-return fines are created automatically at Rs. 10 per overdue day.");
        Btn pay = new Btn("Mark as Paid", Ic.CHECK, Kind.SUCCESS);
        pay.addActionListener(e -> {
            int id = table.selectedId();
            if (id < 0) {
                Toasts.warning("Select a fine in the table first.");
                return;
            }
            Fine f = find(id);
            if (f != null) {
                markPaid(f);
            }
        });
        actions.add(pay);

        JPanel stats = Ui.grid(230, 18, 3);
        stats.add(pending);
        stats.add(collected);
        stats.add(records);
        stats.setPreferredSize(new java.awt.Dimension(10, 140));

        JPanel tools = Ui.transparent(new BorderLayout(14, 0));
        tools.add(filter, BorderLayout.WEST);
        tools.add(count, BorderLayout.EAST);
        table.setWeights(1, 4, 4, 2, 3, 3, 3, 4);
        table.setEmptyText("No fines found");
        table.setActionHandler((row, idx) -> {
            Fine f = find(table.idAtModelRow(row));
            if (f != null && !f.isPaid()) {
                markPaid(f);
            }
        });
        Ui.Card card = new Ui.Card(new BorderLayout(0, 12), 14);
        card.add(tools, BorderLayout.NORTH);
        card.add(table.scrollPane(), BorderLayout.CENTER);

        JPanel body = Ui.transparent(new BorderLayout(0, 14));
        body.add(stats, BorderLayout.NORTH);
        body.add(card, BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);
        filter.onChange(this::reload);
    }

    private Fine find(int id) {
        return App.fines.getAll().find(f -> f.getId() == id);
    }

    @Override
    public void reload() {
        double p = 0, c = 0;
        int pc = 0, cc = 0;
        for (Fine f : App.fines.getAll()) {
            if (f.isPaid()) {
                c += f.getAmount();
                cc++;
            } else {
                p += f.getAmount();
                pc++;
            }
        }
        pending.set(App.money(p), pc + (pc == 1 ? " fine waiting for payment" : " fines waiting for payment"));
        collected.set(App.money(c), cc + (cc == 1 ? " fine paid" : " fines paid"));
        records.set(String.valueOf(pc + cc), "Rs. 10 per day late");

        int mode = filter.getSelected();
        List<Fine> all = new ArrayList<>();
        for (Fine f : App.fines.getAll()) {
            all.add(f);
        }
        List<Object[]> rows = new ArrayList<>();
        for (int i = all.size() - 1; i >= 0; i--) {
            Fine f = all.get(i);
            if ((mode == 1 && f.isPaid()) || (mode == 2 && !f.isPaid())) {
                continue;
            }
            Rental r = App.rentals.findById(f.getRentalId());
            String movie = r == null ? "-" : App.movieTitle(r.getMovieId());
            rows.add(new Object[]{f.getId(), new Title(App.memberName(f.getMemberId())), movie, f.getDaysLate() + " days",
                    new Money(f.getAmount(), f.isPaid() ? Theme.MUTED : Theme.GOLD),
                    f.isPaid() ? new Badge("Paid", Theme.GREEN) : new Badge("Pending", Theme.AMBER),
                    Fmt.date(f.getFineDate()),
                    Actions.pill(f.isPaid() ? "Paid" : "Mark as Paid", Ic.CHECK, Theme.GREEN, !f.isPaid())});
        }
        table.setRows(rows);
        count.setText(rows.size() + " of " + all.size() + " records");
    }

    private void markPaid(Fine f) {
        if (f.isPaid()) {
            Toasts.info("This fine is already paid.");
            return;
        }
        if (!Modal.confirm(App.frame, "Mark fine as paid",
                "Confirm that <b>" + App.memberName(f.getMemberId()) + "</b> has paid <b>" + App.money(f.getAmount()) + "</b> (fine #" + f.getId() + ")?",
                "Mark as Paid", false)) {
            return;
        }
        Task.run("Updating fine...", () -> App.fines.payFine(f.getId()), ok -> {
            if (ok) {
                Toasts.success("Fine #" + f.getId() + " marked as paid");
            } else {
                Toasts.error("The fine could not be updated.");
            }
            App.frame.reloadCurrent();
        });
    }
}
