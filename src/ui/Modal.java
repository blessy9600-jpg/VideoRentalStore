package ui;

import ui.Icons.Ic;
import ui.Ui.Btn;
import ui.Ui.Kind;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;

/** Dark, borderless dialog used for forms and confirmations (no plain grey Swing dialogs). */
public class Modal extends JDialog {

    private final JPanel body = new JPanel(new BorderLayout());
    private final JPanel footer = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
    private final JLabel error = Ui.label(" ", 12.5f, java.awt.Font.PLAIN, Theme.RED);
    private boolean accepted;
    private final int fixedWidth;

    public Modal(Window owner, String title, String subtitle, Ic icon, int width) {
        super(owner, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = Theme.aa(g0.create());
                g.setColor(Theme.CARD);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setPaint(new GradientPaint(0, 0, Theme.PURPLE, getWidth(), 0, Theme.BLUE));
                g.fillRect(0, 0, getWidth(), 3);
                g.setColor(Theme.alpha(Theme.PURPLE, 120));
                g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                g.dispose();
            }
        };
        root.setOpaque(false);
        setContentPane(root);

        JPanel head = Ui.transparent(new BorderLayout(14, 0));
        head.setBorder(new EmptyBorder(22, 26, 8, 20));
        JComponent badge = new JComponent() {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = Theme.aa(g0.create());
                g.setPaint(new GradientPaint(0, 0, Theme.PURPLE, getWidth(), getHeight(), Theme.BLUE));
                g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                Icons.paint(g, icon, 11, 11, 22, Color.WHITE);
                g.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(44, 44));
        head.add(badge, BorderLayout.WEST);
        JPanel titles = Ui.transparent(new java.awt.GridLayout(2, 1));
        titles.add(Ui.label(title, 18f, java.awt.Font.BOLD, Theme.TEXT));
        titles.add(Ui.label(subtitle, 12.5f, java.awt.Font.PLAIN, Theme.MUTED));
        head.add(titles, BorderLayout.CENTER);
        Btn close = new Btn("", Ic.X, Kind.GHOST);
        close.addActionListener(e -> dispose());
        head.add(close, BorderLayout.EAST);
        root.add(head, BorderLayout.NORTH);

        body.setOpaque(false);
        body.setBorder(new EmptyBorder(10, 26, 6, 26));
        root.add(body, BorderLayout.CENTER);

        JPanel south = Ui.transparent(new BorderLayout());
        south.setBorder(new EmptyBorder(0, 26, 22, 26));
        error.setBorder(new EmptyBorder(0, 0, 10, 0));
        south.add(error, BorderLayout.NORTH);
        footer.setOpaque(false);
        south.add(footer, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);

        // drag the dialog by its header
        MouseAdapter drag = new MouseAdapter() {
            int dx, dy;

            @Override
            public void mousePressed(MouseEvent e) {
                dx = e.getXOnScreen() - getX();
                dy = e.getYOnScreen() - getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                setLocation(e.getXOnScreen() - dx, e.getYOnScreen() - dy);
            }
        };
        head.addMouseListener(drag);
        head.addMouseMotionListener(drag);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.fixedWidth = width;
    }

    public JPanel body() {
        return body;
    }

    public void showError(String msg) {
        error.setText(msg == null || msg.isEmpty() ? " " : msg);
    }

    public Btn addButton(String text, Ic ic, Kind kind) {
        Btn b = new Btn(text, ic, kind);
        footer.add(b);
        return b;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void accept() {
        accepted = true;
        dispose();
    }

    /** Packs, centres over the owner window and blocks until closed. */
    public void open() {
        pack();
        setSize(fixedWidth, getHeight());
        validate();
        setSize(fixedWidth, getContentPane().getPreferredSize().height);
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    /** Ready-made yes/no question. Returns true when the user confirmed. */
    public static boolean confirm(Window owner, String title, String message, String yesText, boolean danger) {
        Modal m = new Modal(owner, title, "Please confirm", danger ? Ic.ALERT : Ic.CHECK, 460);
        JLabel text = Ui.label("<html><body style='width:370px'>" + message + "</body></html>", 14f,
                java.awt.Font.PLAIN, Theme.TEXT);
        text.setBorder(BorderFactory.createEmptyBorder(8, 0, 12, 0));
        m.body().add(text, BorderLayout.CENTER);
        Btn cancel = m.addButton("Cancel", null, Kind.SECONDARY);
        cancel.addActionListener(e -> m.dispose());
        Btn yes = m.addButton(yesText, danger ? Ic.TRASH : Ic.CHECK, danger ? Kind.DANGER : Kind.PRIMARY);
        yes.addActionListener(e -> m.accept());
        m.getRootPane().setDefaultButton(yes);
        m.open();
        return m.isAccepted();
    }
}
