package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Common layout of every screen: title + description on the left, action buttons on the right. */
public abstract class Page extends JPanel {

    protected final JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    private final javax.swing.JLabel subtitle;
    protected final JPanel content = Ui.transparent(new BorderLayout());

    protected Page(String title, String description) {
        super(new BorderLayout(0, 18));
        setOpaque(false);
        setBorder(new EmptyBorder(26, 30, 18, 30));
        JPanel head = Ui.transparent(new BorderLayout(20, 0));
        JPanel titles = Ui.transparent(new java.awt.GridLayout(2, 1, 0, 2));
        titles.add(Ui.label(title, 26f, java.awt.Font.BOLD, Theme.TEXT));
        subtitle = Ui.label(description, 13.5f, java.awt.Font.PLAIN, Theme.MUTED);
        titles.add(subtitle);
        head.add(titles, BorderLayout.CENTER);
        head.add(actions, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }

    protected void setSubtitle(String s) {
        subtitle.setText(s);
    }

    /** Called whenever the page becomes visible or its data may have changed. */
    public abstract void reload();
}
