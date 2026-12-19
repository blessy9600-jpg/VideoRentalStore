
package ui;

import model.Member;
import model.Movie;
import model.Rental;
import ui.DataTable.Actions;
import ui.DataTable.Money;
import ui.DataTable.Title;
import ui.Icons.Ic;
import ui.Ui.Btn;
import ui.Ui.Combo;
import ui.Ui.Field;
import ui.Ui.Kind;
import util.Clock;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Rental management: issue, return and renew movies. */
public class RentalsPage extends Page {

    private final Ui.Segmented tabs =
            new Ui.Segmented("Current Rentals", "Rental History");

    private final Field search =
            new Field("Search by movie or member...", Ic.SEARCH);

    private final JLabel count =
            Ui.label("", 13f, java.awt.Font.BOLD, Theme.MUTED);

    private final DataTable table = new DataTable(
            "ID", "Movie", "Member", "Rented On",
            "Due Date", "Returned", "Amount",
            "Status", "Actions"
    );

    private final Btn ret =
            new Btn("Return Movie", Ic.RETURN, Kind.SUCCESS);

    private final Btn renew =
            new Btn("Renew", Ic.REFRESH, Kind.SECONDARY);

    public RentalsPage() {

        super("Rental Management",
                "Issue movies to members, take them back and keep track of due dates.");

        Btn add = new Btn("New Rental", Ic.PLUS, Kind.PRIMARY);

        add.addActionListener(e -> newRental());
        ret.addActionListener(e -> returnSelected());
        renew.addActionListener(e -> renewSelected());

        actions.add(renew);
        actions.add(ret);
        actions.add(add);

        JPanel tools = Ui.transparent(new BorderLayout(14, 0));

        tools.add(tabs, BorderLayout.WEST);
        tools.add(search, BorderLayout.CENTER);
        tools.add(count, BorderLayout.EAST);

        table.setWeights(1, 5, 4, 3, 3, 3, 3, 3, 3);

        table.setActionHandler((row, idx) -> {

            Rental r = App.rentals.findById(
                    table.idAtModelRow(row));

            if (r == null) {
                return;
            }

            if (idx == 0) {
                doReturn(r);
            } else {
                doRenew(r);
            }
        });

        Ui.Card card = new Ui.Card(
                new BorderLayout(0, 12), 14);

        card.add(tools, BorderLayout.NORTH);
        card.add(table.scrollPane(), BorderLayout.CENTER);

        content.add(card, BorderLayout.CENTER);

        tabs.onChange(this::reload);

        search.getDocument().addDocumentListener(
                new DocumentListener() {

            public void insertUpdate(DocumentEvent e) {
                reload();
            }

            public void removeUpdate(DocumentEvent e) {
                reload();
            }

            public void changedUpdate(DocumentEvent e) {
            }
        });
    }

    @Override
    public void reload() {

        boolean current = tabs.getSelected() == 0;

        String k = search.getText().trim().toLowerCase();

        ret.setVisible(current);
        renew.setVisible(current);

        List<Object[]> rows = new ArrayList<>();

        int total = 0;

        List<Rental> all = new ArrayList<>();

        for (Rental r : App.rentals.getAll()) {
            all.add(r);
        }

        for (int i = all.size() - 1; i >= 0; i--) {

            Rental r = all.get(i);

            if (r.isIssued() != current) {
                continue;
            }

            total++;

            String mv = App.movieTitle(r.getMovieId());
            String mb = App.memberName(r.getMemberId());

            if (!k.isEmpty()
                    && !mv.toLowerCase().contains(k)
                    && !mb.toLowerCase().contains(k)) {
                continue;
            }

            Actions a = current
                    ? new Actions(
                            new Ic[]{Ic.RETURN, Ic.REFRESH},
                            new Color[]{Theme.GREEN, Theme.BLUE},
                            new String[]{
                                "Return movie",
                                "Renew rental"
                            })
                    : new Actions(
                            new Ic[]{},
                            new Color[]{},
                            new String[]{});

            rows.add(new Object[]{
                r.getId(),
                new Title(mv),
                mb,
                Fmt.date(r.getRentDate()),
                Fmt.date(r.getDueDate()),
                Fmt.date(r.getReturnDate()),
                new Money(r.getRentAmount(), Theme.TEXT),
                Fmt.status(r),
                a
            });
        }

        table.setRows(rows);

        table.setEmptyText(
                current
                        ? "No movies are currently rented out"
                        : "No returned rentals yet");

        count.setText(rows.size() + " of " + total);
    }

    private Rental selected() {

        int id = table.selectedId();

        if (id < 0) {
            Toasts.warning("Select a rental in the table first.");
            return null;
        }

        return App.rentals.findById(id);
    }

    private void returnSelected() {

        Rental r = selected();

        if (r != null) {
            doReturn(r);
        }
    }

    private void renewSelected() {

        Rental r = selected();

        if (r != null) {
            doRenew(r);
        }
    }

    private void doReturn(Rental r) {

        String title = App.movieTitle(r.getMovieId());

        Task.run("Returning movie...",
                () -> App.rentals.returnMovie(r.getId()),
                fine -> {

                    if (fine != null) {

                        Toasts.warning(
                                "\"" + title
                                + "\" returned late - a fine of "
                                + App.money(fine.getAmount())
                                + " was added");

                    } else {

                        Toasts.success(
                                "\"" + title
                                + "\" returned successfully");
                    }

                    App.frame.reloadCurrent();
                });
    }

    private void doRenew(Rental r) {

        Modal d = new Modal(
                App.frame,
                "Renew Rental",
                "Extend the due date of rental #" + r.getId(),
                Ic.REFRESH,
                440
        );

        Combo<String> days = new Combo<>();

        for (int i = 1; i <= 7; i++) {

            days.addItem(
                    i + (i == 1 ? " day" : " days"));
        }

        JLabel info = Ui.label(
                "Current due date: " + Fmt.date(r.getDueDate()),
                13f,
                java.awt.Font.PLAIN,
                Theme.MUTED
        );

        JPanel f = Forms.panel();

        Forms.add(f, "EXTRA DAYS (1 - 7)", days, 0, 0, 2);

        d.body().add(f, BorderLayout.CENTER);
        d.body().add(info, BorderLayout.SOUTH);

        d.addButton("Cancel", null, Kind.SECONDARY)
                .addActionListener(e -> d.dispose());

        Btn ok = d.addButton(
                "Renew", Ic.CHECK, Kind.PRIMARY);

        d.getRootPane().setDefaultButton(ok);

        ok.addActionListener(e -> {

            int extraDays = days.getSelectedIndex() + 1;

            Task.run(
                    "Renewing...",
                    () -> App.rentals.renewRental(
                            r.getId(), extraDays),

                    done -> {

                        d.accept();

                        Toasts.success(
                                "Rental renewed - new due date "
                                + Fmt.date(done.getDueDate()));

                        App.frame.reloadCurrent();
                    },

                    d::showError,
                    ok
            );
        });

        d.open();
    }
    @SuppressWarnings("unchecked")

    private void newRental() {

        List<Movie> avail = new ArrayList<>();

        for (Movie m : App.movies.getAvailableMovies()) {
            avail.add(m);
        }

        if (App.members.getAll().isEmpty()) {

            Toasts.warning("Register a member first.");
            return;
        }

        if (avail.isEmpty()) {

            Toasts.warning(
                    "No movie has a free copy right now.");

            return;
        }

        Modal d = new Modal(
                App.frame,
                "New Rental",
                "Issue a movie to a member",
                Ic.TICKET,
                600
        );

        Combo<Item<Member>> member = new Combo<>();

        for (Member m : App.members.getAll()) {

            member.addItem(
                    new Item<>(
                            m,
                            m.getName()
                            + "  (#" + m.getId() + ")  - "
                            + App.rentals.activeRentalCount(m.getId())
                            + " active"
                    )
            );
        }

        Combo<Item<Movie>> movie = new Combo<>();

        for (Movie m : avail) {

            movie.addItem(
                    new Item<>(
                            m,
                            m.getTitle()
                            + "  -  Rs. "
                            + (int) m.getRentPerDay()
                            + "/day  -  "
                            + m.getAvailableCopies()
                            + " left"
                    )
            );
        }

        Field rentDate = new Field(null, Ic.CALENDAR);

        rentDate.setText(Fmt.date(Clock.today()));
        rentDate.setEditable(false);

        Combo<String> days = new Combo<>();

        for (int i = 1; i <= 14; i++) {

            days.addItem(
                    i + (i == 1 ? " day" : " days"));
        }

        days.setSelectedIndex(2);

        Field due = new Field(null, Ic.CLOCK);
        due.setEditable(false);

        JLabel total = Ui.label(
                "",
                20f,
                java.awt.Font.BOLD,
                Theme.GOLD
        );

        Runnable recalc = () -> {

            int n = days.getSelectedIndex() + 1;

            due.setText(
                    Fmt.date(Clock.today().plusDays(n)));

            Item<Movie> mv =
                    (Item<Movie>) movie.getSelectedItem();

            total.setText(
                    mv == null
                            ? ""
                            : App.money(
                                    mv.value.getRentPerDay() * n));
        };

        days.addActionListener(e -> recalc.run());
        movie.addActionListener(e -> recalc.run());

        recalc.run();

        JPanel f = Forms.panel();

        Forms.add(f, "SELECT MEMBER", member, 0, 0, 2);
        Forms.add(f, "SELECT MOVIE", movie, 0, 1, 2);

        Forms.add(f, "RENTAL DATE", rentDate, 0, 2, 1);
        Forms.add(f, "RENTAL PERIOD", days, 1, 2, 1);

        Forms.add(f, "DUE DATE", due, 0, 3, 1);

        JPanel totalBox =
                Ui.transparent(new BorderLayout());

        totalBox.add(total, BorderLayout.CENTER);

        totalBox.setPreferredSize(
                new java.awt.Dimension(10, 42));

        Forms.add(f, "TOTAL RENT", totalBox, 1, 3, 1);

        d.body().add(f, BorderLayout.CENTER);

        d.addButton("Cancel", null, Kind.SECONDARY)
                .addActionListener(e -> d.dispose());

        Btn ok = d.addButton(
                "Issue Movie", Ic.CHECK, Kind.PRIMARY);

        d.getRootPane().setDefaultButton(ok);

        ok.addActionListener(e -> {

            Item<Member> mb =
                    (Item<Member>) member.getSelectedItem();

            Item<Movie> mv =
                    (Item<Movie>) movie.getSelectedItem();

            if (mb == null || mv == null) {

                d.showError(
                        "Please select both member and movie.");

                return;
            }

            int n = days.getSelectedIndex() + 1;

            d.showError("");

            Task.run(
                    "Issuing movie...",

                    () -> App.rentals.issueMovie(
                            mv.value.getId(),
                            mb.value.getId(),
                            n
                    ),

                    r -> {

                        d.accept();

                        Toasts.success(
                                "\"" + mv.value.getTitle()
                                + "\" issued to "
                                + mb.value.getName()
                                + " - due "
                                + Fmt.date(r.getDueDate())
                        );

                        App.frame.reloadCurrent();
                    },

                    d::showError,
                    ok
            );
        });

        d.open();
    }

    private static final class Item<T> {

        final T value;
        final String text;

        Item(T v, String t) {

            value = v;
            text = t;
        }

        @Override
        public String toString() {

            return text;
        }
    }
}
