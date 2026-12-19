package ui;


import model.Store;
import ui.DataTable.Actions;
import ui.DataTable.Title;
import ui.Icons.Ic;
import ui.Ui.Btn;
import ui.Ui.Field;
import ui.Ui.Kind;
import util.Clock;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Store branches, demo clock and data tools. */
public class SettingsPage extends Page {

    private final Field storeName = new Field("Branch name", Ic.STORE);
    private final Field storeCity = new Field("City", null);
    private final Field storePhone = new Field("Phone", null);
    private final JLabel storeError = Ui.label(" ", 12.5f, java.awt.Font.PLAIN, Theme.RED);
    private final DataTable stores = new DataTable("ID", "Branch", "City", "Phone", "Movies", "Actions");
    private final JLabel today = Ui.label("", 22f, java.awt.Font.BOLD, Theme.GOLD);
    private final JLabel offset = Ui.label("", 12.5f, java.awt.Font.PLAIN, Theme.MUTED);
    private final Btn addStore = new Btn("Add Branch", Ic.PLUS, Kind.PRIMARY);

    public SettingsPage() {
        super("Settings", "Manage store branches, the demo calendar and the sample data.");
        Ui.ScrollPanel body = new Ui.ScrollPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // ---- store branches
        Ui.Card branches = new Ui.Card(new BorderLayout(0, 12), 16);
        branches.add(DashboardPage.sectionTitle("Store Branches", "Every movie is stocked at one branch"), BorderLayout.NORTH);
        JPanel form = Forms.panel();
        Forms.add(form, "BRANCH NAME", storeName, 0, 0, 2);
        Forms.add(form, "CITY", storeCity, 0, 1, 1);
        Forms.add(form, "PHONE", storePhone, 1, 1, 1);
        JPanel mid = Ui.transparent(new BorderLayout());
        mid.add(form, BorderLayout.NORTH);
        JPanel add = Ui.transparent(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        add.add(addStore);
        JPanel low = Ui.transparent(new BorderLayout());
        low.add(storeError, BorderLayout.NORTH);
        low.add(add, BorderLayout.CENTER);
        mid.add(low, BorderLayout.CENTER);
        stores.setWeights(1, 7, 3, 4, 2, 2);
        stores.setActionHandler((row, idx) -> deleteStore(App.stores.findById(stores.idAtModelRow(row))));
        JPanel south = Ui.transparent(new BorderLayout(0, 10));
        south.add(mid, BorderLayout.NORTH);
        south.add(stores.fitPanel(), BorderLayout.CENTER);
        branches.add(south, BorderLayout.CENTER);
        addStore.addActionListener(e -> addStore());

        // ---- demo calendar
        Ui.Card clock = new Ui.Card(new BorderLayout(0, 12), 16);
        clock.add(DashboardPage.sectionTitle("Store Calendar", "Move time forward to demonstrate overdue rentals and fines"), BorderLayout.NORTH);
        JPanel cbody = Ui.transparent(new BorderLayout(0, 14));
        JPanel when = Ui.transparent(new java.awt.GridLayout(2, 1, 0, 2));
        when.add(today);
        when.add(offset);
        cbody.add(when, BorderLayout.NORTH);
        JPanel btns = Ui.transparent(new java.awt.GridLayout(1, 4, 8, 0));
        for (int d : new int[]{1, 3, 7}) {
            Btn b = new Btn("+" + d + (d == 1 ? " day" : " days"), Ic.CALENDAR, Kind.SECONDARY);
            b.addActionListener(e -> setOffset(Clock.getOffset() + d));
            btns.add(b);
        }
        Btn back = new Btn("Today", Ic.CLOCK, Kind.GHOST);
        back.addActionListener(e -> setOffset(0));
        btns.add(back);
        cbody.add(btns, BorderLayout.CENTER);
        clock.add(cbody, BorderLayout.CENTER);

        // ---- data & about
        Ui.Card data = new Ui.Card(new BorderLayout(0, 12), 16);
        data.add(DashboardPage.sectionTitle("Data & About", "Database connection and sample data"), BorderLayout.NORTH);
        JPanel dbody = Ui.transparent(new BorderLayout(0, 12));
        dbody.add(Ui.label("<html><body style='width:340px'>" + dbInfo() + "</body></html>", 13f, java.awt.Font.PLAIN, Theme.TEXT), BorderLayout.NORTH);
        JPanel dbtn = Ui.transparent(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        Btn reset = new Btn("Reset sample data", Ic.REFRESH, Kind.DANGER);
        reset.addActionListener(e -> resetData());
        dbtn.add(reset);
        dbody.add(dbtn, BorderLayout.CENTER);
        data.add(dbody, BorderLayout.CENTER);

        branches.setAlignmentX(LEFT_ALIGNMENT);
        body.add(branches);
        body.add(javax.swing.Box.createVerticalStrut(14));
        JPanel row = Ui.grid(440, 18, 2);
        row.add(clock);
        row.add(data);
        body.add(row);
        content.add(Ui.scroll(body), BorderLayout.CENTER);
    }

    private static String dbInfo() {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException e) {
            return "db.properties not found.";
        }
        String url = p.getProperty("db.url", "?");
        int q = url.indexOf('?');
        if (q > 0) {
            url = url.substring(0, q);
        }
        return "<b>Database</b><br>" + url + "<br><b>User</b><br>" + p.getProperty("db.user", "?")
                + "<br><br><span style='color:#8D98BF'>Resetting deletes every record and loads the sample movies, members and rentals again.</span>";
    }

    @Override
    public void reload() {
        today.setText(Fmt.longDate(Clock.today()));
        int off = Clock.getOffset();
        offset.setText(off == 0 ? "Showing the real date" : "Demo calendar: " + off + (off == 1 ? " day" : " days") + " ahead of the real date");
        List<Object[]> rows = new ArrayList<>();
        for (Store s : App.stores.getAll()) {
            int n = App.movies.getAll().filter(m -> m.getStoreId() == s.getId()).size();
            rows.add(new Object[]{s.getId(), new Title(s.getName()), s.getCity() == null ? "" : s.getCity(),
                    s.getPhone() == null ? "" : s.getPhone(), n,
                    new Actions(new Ic[]{Ic.TRASH}, new Color[]{Theme.RED}, new String[]{"Delete branch"})});
        }
        stores.setRows(rows);
        stores.setPreferredScrollableViewportSize(new Dimension(10, 50 * Math.max(1, rows.size())));
    }

    private void addStore() {
        String n = storeName.getText().trim();
        if (n.isEmpty()) {
            storeName.setError(true);
            storeError.setText("Enter the branch name.");
            return;
        }
        storeError.setText(" ");
        Task.run("Saving branch...", () -> App.stores.addStore(n, storeCity.getText().trim(), storePhone.getText().trim()), s -> {
            Toasts.success("Branch \"" + s.getName() + "\" added successfully");
            storeName.setText("");
            storeCity.setText("");
            storePhone.setText("");
            App.frame.reloadCurrent();
        }, m -> storeError.setText(m), addStore);
    }

    private void deleteStore(Store s) {
        if (s == null) {
            return;
        }
        if (!Modal.confirm(App.frame, "Delete branch", "Delete <b>" + s.getName() + "</b>? Branches that still stock movies cannot be deleted.", "Delete", true)) {
            return;
        }
        Task.run("Deleting branch...", () -> App.stores.deleteStore(s.getId()), ok -> {
            if (ok) {
                Toasts.success("Branch \"" + s.getName() + "\" deleted");
            } else {
                Toasts.error("The branch could not be deleted.");
            }
            App.frame.reloadCurrent();
        });
    }

    private void setOffset(int days) {
        Task.run("Updating calendar...", () -> {
            App.admin.saveClockOffset(days);
            Clock.setOffset(days);
            return days;
        }, d -> {
            Toasts.info(d == 0 ? "Calendar is back to the real date" : "Store date moved to " + Fmt.date(Clock.today()));
            App.frame.reloadCurrent();
        });
    }

    private void resetData() {
        if (!Modal.confirm(App.frame, "Reset sample data", "This deletes <b>all</b> movies, members, rentals and fines and loads the sample data again. Continue?", "Reset", true)) {
            return;
        }
        Task.run("Resetting data...", () -> {
            App.admin.reset();
            App.load();
            return true;
        }, ok -> {
            Toasts.success("Sample data restored");
            App.frame.reloadAll();
        });
    }
}
