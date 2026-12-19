package ui;

import model.Movie;
import model.Store;
import ui.DataTable.Actions;
import ui.DataTable.Chip;
import ui.DataTable.Money;
import ui.DataTable.Stock;
import ui.DataTable.Title;
import ui.Icons.Ic;
import ui.Ui.Btn;
import ui.Ui.Combo;
import ui.Ui.Field;
import ui.Ui.Kind;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Movie management: search, filter, add, edit and delete movies. */
public class MoviesPage extends Page {

    private static final String[] GENRES = {"Action", "Adventure", "Animation", "Comedy", "Drama", "Horror", "Romance", "Sci-Fi", "Thriller"};
    private static final String[] LANGS = {"English", "Hindi", "Tamil", "Telugu", "Malayalam", "Kannada"};

    private final Field search = new Field("Search by title, genre or language...", Ic.SEARCH);
    private final Combo<String> genre = new Combo<>();
    private final Combo<String> language = new Combo<>();
    private final JLabel count = Ui.label("", 13f, java.awt.Font.BOLD, Theme.MUTED);
    private final DataTable table = new DataTable("ID", "Movie", "Genre", "Language", "Year", "Rental Price", "Available", "Actions");
    private boolean loading;

    public MoviesPage() {
        super("Movie Management", "Manage your catalogue - add new titles, edit details and track available copies.");
        Btn add = new Btn("Add Movie", Ic.PLUS, Kind.PRIMARY);
        add.addActionListener(e -> openForm(null));
        actions.add(add);

        JPanel tools = Ui.transparent(new BorderLayout(12, 0));
        JPanel filters = Ui.transparent(new java.awt.GridLayout(1, 2, 12, 0));
        filters.add(genre);
        filters.add(language);
        filters.setPreferredSize(new java.awt.Dimension(340, 42));
        tools.add(search, BorderLayout.CENTER);
        JPanel right = Ui.transparent(new BorderLayout(14, 0));
        right.add(filters, BorderLayout.CENTER);
        right.add(count, BorderLayout.EAST);
        tools.add(right, BorderLayout.EAST);

        table.setWeights(1, 8, 3, 3, 2, 3, 4, 3);
        table.setEmptyText("No movies match your search");
        table.setActionHandler((row, idx) -> {
            Movie m = App.movies.findById(table.idAtModelRow(row));
            if (m == null) {
                return;
            }
            if (idx == 0) {
                openForm(m);
            } else {
                delete(m);
            }
        });

        Ui.Card card = new Ui.Card(new BorderLayout(0, 12), 14);
        card.add(tools, BorderLayout.NORTH);
        card.add(table.scrollPane(), BorderLayout.CENTER);
        content.add(card, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                reload();
            }

            public void removeUpdate(DocumentEvent e) {
                reload();
            }

            public void changedUpdate(DocumentEvent e) {
            }
        });
        genre.addActionListener(e -> reload());
        language.addActionListener(e -> reload());
    }

    private void refillFilters() {
        loading = true;
        Object g = genre.getSelectedItem(), l = language.getSelectedItem();
        Set<String> gs = new LinkedHashSet<>(), ls = new LinkedHashSet<>();
        for (Movie m : App.movies.getAll()) {
            if (m.getGenre() != null && !m.getGenre().isEmpty()) {
                gs.add(m.getGenre());
            }
            ls.add(m.getLanguage());
        }
        genre.removeAllItems();
        genre.addItem("All genres");
        gs.forEach(genre::addItem);
        language.removeAllItems();
        language.addItem("All languages");
        ls.forEach(language::addItem);
        genre.setSelectedItem(g != null && gs.contains(g) ? g : "All genres");
        language.setSelectedItem(l != null && ls.contains(l) ? l : "All languages");
        loading = false;
    }

    @Override
    public void reload() {
        if (loading) {
            return;
        }
        if (genre.getItemCount() == 0 || filtersStale()) {
            refillFilters();
        }
        String k = search.getText().trim().toLowerCase();
        String g = String.valueOf(genre.getSelectedItem()), l = String.valueOf(language.getSelectedItem());
        boolean anyG = g.equals("All genres") || g.equals("null"), anyL = l.equals("All languages") || l.equals("null");
        List<Object[]> rows = new ArrayList<>();
        int total = App.movies.getAll().size();
        // the linked list does the filtering
        for (Movie m : App.movies.getAll().filter(m ->
                (k.isEmpty() || m.getTitle().toLowerCase().contains(k)
                        || (m.getGenre() != null && m.getGenre().toLowerCase().contains(k))
                        || m.getLanguage().toLowerCase().contains(k))
                        && (anyG || g.equals(m.getGenre())) && (anyL || l.equals(m.getLanguage())))) {
            rows.add(new Object[]{m.getId(), new Title(m.getTitle()), new Chip(m.getGenre()), m.getLanguage(), m.getYear(),
                    new Money(m.getRentPerDay()), new Stock(m.getAvailableCopies(), m.getTotalCopies()),
                    new Actions(new Ic[]{Ic.EDIT, Ic.TRASH}, new Color[]{Theme.BLUE, Theme.RED}, new String[]{"Edit movie", "Delete movie"})});
        }
        table.setRows(rows);
        count.setText(rows.size() + " of " + total + " movies");
    }

    private boolean filtersStale() {
        Set<String> gs = new LinkedHashSet<>(), ls = new LinkedHashSet<>();
        for (Movie m : App.movies.getAll()) {
            if (m.getGenre() != null && !m.getGenre().isEmpty()) {
                gs.add(m.getGenre());
            }
            ls.add(m.getLanguage());
        }
        return gs.size() + 1 != genre.getItemCount() || ls.size() + 1 != language.getItemCount();
    }

    private void delete(Movie m) {
        if (!Modal.confirm(App.frame, "Delete movie",
                "Delete <b>" + m.getTitle() + "</b> permanently? Movies that already have rental history cannot be deleted.",
                "Delete", true)) {
            return;
        }
        Task.run("Deleting movie...", () -> App.movies.deleteMovie(m.getId()), ok -> {
            if (ok) {
                Toasts.success("Movie \"" + m.getTitle() + "\" deleted");
            } else {
                Toasts.error("The movie could not be deleted.");
            }
            App.frame.reloadCurrent();
        });
    }

    private void openForm(Movie edit) {
        if (App.stores.getAll().isEmpty()) {
            Toasts.warning("Add a store branch first (Settings > Store Branches).");
            return;
        }
        Modal d = new Modal(App.frame, edit == null ? "Add New Movie" : "Edit Movie",
                edit == null ? "Enter the details of the new title" : "Update the details of movie #" + edit.getId(),
                Ic.FILM, 560);
        Field title = new Field("e.g. Inception", null);
        Combo<String> g = new Combo<>();
        g.setEditable(true);
        for (String s : GENRES) {
            g.addItem(s);
        }
        Combo<String> lang = new Combo<>();
        lang.setEditable(true);
        for (String s : LANGS) {
            lang.addItem(s);
        }
        Field year = new Field("e.g. 2010", null);
        Field price = new Field("e.g. 50", null);
        Field copies = new Field("e.g. 3", null);
        Combo<StoreItem> store = new Combo<>();
        for (Store s : App.stores.getAll()) {
            store.addItem(new StoreItem(s));
        }
        if (edit != null) {
            title.setText(edit.getTitle());
            g.setSelectedItem(edit.getGenre());
            lang.setSelectedItem(edit.getLanguage());
            year.setText(String.valueOf(edit.getYear()));
            price.setText(String.valueOf(edit.getRentPerDay()));
            copies.setText(String.valueOf(edit.getTotalCopies()));
            for (int i = 0; i < store.getItemCount(); i++) {
                if (store.getItemAt(i).store.getId() == edit.getStoreId()) {
                    store.setSelectedIndex(i);
                }
            }
        } else {
            g.setSelectedIndex(0);
            lang.setSelectedIndex(0);
            year.setText("2024");
        }
        JPanel f = Forms.panel();
        Forms.add(f, "MOVIE TITLE", title, 0, 0, 2);
        Forms.add(f, "GENRE", g, 0, 1, 1);
        Forms.add(f, "LANGUAGE", lang, 1, 1, 1);
        Forms.add(f, "RELEASE YEAR", year, 0, 2, 1);
        Forms.add(f, "RENTAL PRICE PER DAY (Rs.)", price, 1, 2, 1);
        Forms.add(f, "TOTAL COPIES", copies, 0, 3, 1);
        Forms.add(f, "STORE BRANCH", store, 1, 3, 1);
        d.body().add(f, BorderLayout.CENTER);

        Btn cancel = d.addButton("Cancel", null, Kind.SECONDARY);
        cancel.addActionListener(e -> d.dispose());
        Btn save = d.addButton(edit == null ? "Save Movie" : "Update Movie", Ic.CHECK, Kind.PRIMARY);
        d.getRootPane().setDefaultButton(save);
        save.addActionListener(e -> {
            final String t = title.getText().trim();
            final String gen = String.valueOf(g.getEditor().getItem()).trim();
            final String lan = String.valueOf(lang.getEditor().getItem()).trim();
            final int y, c;
            final double p;
            try {
                if (t.isEmpty()) {
                    title.setError(true);
                    throw new IllegalArgumentException("Enter the movie title.");
                }
                y = Forms.intOf(year.getText(), "release year", 1888, 2100);
                p = Forms.moneyOf(price.getText(), "rental price");
                c = Forms.intOf(copies.getText(), "number of copies", 1, 1000);
            } catch (IllegalArgumentException ex) {
                d.showError(ex.getMessage());
                return;
            }
            final int storeId = ((StoreItem) store.getSelectedItem()).store.getId();
            d.showError("");
            Task.run("Saving...", () -> edit == null
                            ? App.movies.addMovie(storeId, t, gen, lan, y, p, c)
                            : App.movies.updateMovie(edit.getId(), storeId, t, gen, lan, y, p, c),
                    saved -> {
                        d.accept();
                        Toasts.success("Movie \"" + saved.getTitle() + "\" " + (edit == null ? "added" : "updated") + " successfully");
                        App.frame.reloadCurrent();
                    }, d::showError, save);
        });
        d.open();
    }

    private static final class StoreItem {
        final Store store;

        StoreItem(Store s) {
            store = s;
        }

        @Override
        public String toString() {
            return store.getName();
        }
    }
}
