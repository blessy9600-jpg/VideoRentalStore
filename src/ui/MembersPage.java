package ui;

import model.Member;
import ui.DataTable.Actions;
import ui.DataTable.Badge;
import ui.DataTable.Title;
import ui.Icons.Ic;
import ui.Ui.Btn;
import ui.Ui.Field;
import ui.Ui.Kind;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Member management: registration form, search, member table with edit/delete. */
public class MembersPage extends Page {

    private final Field name = new Field("Full name", Ic.USER);
    private final Field phone = new Field("10-digit mobile number", null);
    private final Field email = new Field("name@example.com", null);
    private final Field search = new Field("Search members by name, phone or email...", Ic.SEARCH);
    private final JLabel formTitle = Ui.label("Register New Member", 17f, java.awt.Font.BOLD, Theme.TEXT);
    private final JLabel formHint = Ui.label("Fill in the details and press Save", 12.5f, java.awt.Font.PLAIN, Theme.MUTED);
    private final JLabel formError = Ui.label(" ", 12.5f, java.awt.Font.PLAIN, Theme.RED);
    private final Btn save = new Btn("Save Member", Ic.CHECK, Kind.PRIMARY);
    private final JLabel count = Ui.label("", 13f, java.awt.Font.BOLD, Theme.MUTED);
    private final DataTable table = new DataTable("ID", "Member", "Phone", "Email", "Joined", "Rentals", "Actions");
    private final JPanel body = Ui.transparent(new BorderLayout(18, 18));
    private final Ui.Card formCard;
    private Member editing;
    private int holderWidth = 360;

    public MembersPage() {
        super("Member Management", "Register customers, keep their contact details up to date and see their activity.");

        JPanel form = Forms.panel();
        Forms.add(form, "FULL NAME", name, 0, 0, 2);
        Forms.add(form, "PHONE NUMBER", phone, 0, 1, 2);
        Forms.add(form, "EMAIL ADDRESS", email, 0, 2, 2);
        Btn clear = new Btn("Clear", Ic.X, Kind.SECONDARY);
        clear.addActionListener(e -> clearForm());
        save.addActionListener(e -> save());
        JPanel buttons = Ui.transparent(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        buttons.add(save);
        buttons.add(clear);

        JPanel head = Ui.transparent(new java.awt.GridLayout(2, 1, 0, 2));
        head.add(formTitle);
        head.add(formHint);
        head.setBorder(new javax.swing.border.EmptyBorder(0, 2, 16, 0));

        formCard = new Ui.Card(new BorderLayout(), 18);
        formCard.add(head, BorderLayout.NORTH);
        JPanel mid = Ui.transparent(new BorderLayout());
        mid.add(form, BorderLayout.NORTH);
        JPanel low = Ui.transparent(new BorderLayout());
        low.add(formError, BorderLayout.NORTH);
        low.add(buttons, BorderLayout.CENTER);
        mid.add(low, BorderLayout.CENTER);
        formCard.add(mid, BorderLayout.CENTER);

        table.setWeights(1, 6, 4, 7, 4, 3, 3);
        table.setEmptyText("No members found");
        table.setActionHandler((row, idx) -> {
            Member m = App.members.findById(table.idAtModelRow(row));
            if (m == null) {
                return;
            }
            if (idx == 0) {
                startEdit(m);
            } else {
                delete(m);
            }
        });
        JPanel tools = Ui.transparent(new BorderLayout(12, 0));
        tools.add(search, BorderLayout.CENTER);
        tools.add(count, BorderLayout.EAST);
        Ui.Card tableCard = new Ui.Card(new BorderLayout(0, 12), 14);
        tableCard.add(tools, BorderLayout.NORTH);
        tableCard.add(table.scrollPane(), BorderLayout.CENTER);

        JPanel formHolder = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(holderWidth, super.getPreferredSize().height);
            }
        };
        formHolder.setOpaque(false);
        formHolder.add(formCard, BorderLayout.NORTH);
        body.add(formHolder, BorderLayout.WEST);
        body.add(tableCard, BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);

        // narrow window: the form moves above the table
        content.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean narrow = content.getWidth() < 760;
                holderWidth = narrow ? 10 : content.getWidth() < 980 ? 320 : 360;
                body.remove(formHolder);
                body.add(formHolder, narrow ? BorderLayout.NORTH : BorderLayout.WEST);
                body.revalidate();
            }
        });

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
    }

    @Override
    public void reload() {
        String k = search.getText().trim().toLowerCase();
        List<Object[]> rows = new ArrayList<>();
        for (Member m : App.members.getAll().filter(m -> k.isEmpty() || m.getName().toLowerCase().contains(k)
                || (m.getPhone() != null && m.getPhone().contains(k))
                || (m.getEmail() != null && m.getEmail().toLowerCase().contains(k)))) {
            int active = App.rentals.activeRentalCount(m.getId());
            rows.add(new Object[]{m.getId(), new Title(m.getName()), m.getPhone() == null ? "" : m.getPhone(),
                    m.getEmail() == null ? "" : m.getEmail(), Fmt.date(m.getJoinDate()),
                    new Badge(active + " / 3", active == 0 ? Theme.MUTED : active >= 3 ? Theme.AMBER : Theme.BLUE),
                    new Actions(new Ic[]{Ic.EDIT, Ic.TRASH}, new Color[]{Theme.BLUE, Theme.RED}, new String[]{"Edit member", "Delete member"})});
        }
        table.setRows(rows);
        count.setText(rows.size() + " of " + App.members.getAll().size() + " members");
    }

    private void clearForm() {
        editing = null;
        name.setText("");
        phone.setText("");
        email.setText("");
        formTitle.setText("Register New Member");
        formHint.setText("Fill in the details and press Save");
        formError.setText(" ");
        save.setText("Save Member");
        table.clearSelection();
    }

    private void startEdit(Member m) {
        editing = m;
        name.setText(m.getName());
        phone.setText(m.getPhone() == null ? "" : m.getPhone());
        email.setText(m.getEmail() == null ? "" : m.getEmail());
        formTitle.setText("Edit Member #" + m.getId());
        formHint.setText("Change the details and press Update");
        formError.setText(" ");
        save.setText("Update Member");
        name.requestFocusInWindow();
    }

    private void save() {
        String n = name.getText().trim();
        if (n.isEmpty()) {
            name.setError(true);
            formError.setText("Enter the member's name.");
            return;
        }
        formError.setText(" ");
        final Member target = editing;
        final String p = phone.getText().trim(), em = email.getText().trim();
        if (!em.isEmpty() && !em.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            email.setError(true);
            formError.setText("Enter a valid email address.");
            return;
        }
        Task.run("Saving member...", () -> target == null ? App.members.addMember(n, p, em)
                        : App.members.updateMember(target.getId(), n, p, em),
                saved -> {
                    Toasts.success("Member \"" + saved.getName() + "\" " + (target == null ? "registered" : "updated") + " successfully");
                    clearForm();
                    App.frame.reloadCurrent();
                }, msg -> formError.setText(msg), save);
    }

    private void delete(Member m) {
        if (!Modal.confirm(App.frame, "Delete member",
                "Delete <b>" + m.getName() + "</b>? Members who have rental history cannot be deleted.", "Delete", true)) {
            return;
        }
        Task.run("Deleting member...", () -> App.members.deleteMember(m.getId()), ok -> {
            if (ok) {
                Toasts.success("Member \"" + m.getName() + "\" deleted");
                if (editing != null && editing.getId() == m.getId()) {
                    clearForm();
                }
            } else {
                Toasts.error("The member could not be deleted.");
            }
            App.frame.reloadCurrent();
        });
    }
}
