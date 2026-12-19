package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/** The main window: fixed sidebar on the left, the selected page on the right. */
public class MainFrame extends JFrame {

    private static final String[][] NAV = {
            {"Dashboard", "Dashboard", "HOME"},
            {"Movies", "Movie Management", "FILM"},
            {"Members", "Member Management", "USERS"},
            {"Rentals", "Rental Management", "TICKET"},
            {"Fines", "Fine Management", "COIN"},
            {"Reports", "Reports", "CHART"},
            {"Settings", "Settings", "GEAR"},
            {"Exit", "Exit", "EXIT"},
    };

    private final CardLayout cards = new CardLayout();
    private final JPanel center;
    private final Sidebar sidebar;
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private String current = "Dashboard";

    public MainFrame() {
        super("Video Rental Store");
        setIconImage(Sidebar.logoImage(64));
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exit();
            }
        });

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = Theme.aa(g0.create());
                g.setColor(Theme.BG);
                g.fillRect(0, 0, getWidth(), getHeight());
                float r = Math.max(getWidth(), getHeight()) * 0.55f;
                g.setPaint(new RadialGradientPaint(getWidth() * 0.92f, 0, r, new float[]{0f, 1f},
                        new Color[]{Theme.alpha(Theme.PURPLE, 46), Theme.alpha(Theme.PURPLE, 0)}));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setPaint(new RadialGradientPaint(getWidth() * 0.25f, getHeight(), r * 0.8f, new float[]{0f, 1f},
                        new Color[]{Theme.alpha(Theme.BLUE, 28), Theme.alpha(Theme.BLUE, 0)}));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.dispose();
            }
        };
        setContentPane(root);

        sidebar = new Sidebar(NAV, this::navigate);
        root.add(sidebar, BorderLayout.WEST);
        center = new JPanel(cards);
        center.setOpaque(false);
        root.add(center, BorderLayout.CENTER);

        addPage("Dashboard", new DashboardPage());
        addPage("Movies", new MoviesPage());
        addPage("Members", new MembersPage());
        addPage("Rentals", new RentalsPage());
        addPage("Fines", new FinesPage());
        addPage("Reports", new ReportsPage());
        addPage("Settings", new SettingsPage());

        Toasts.install(getLayeredPane());
        setGlassPane(Busy.get());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                sidebar.setCompact(getWidth() < 1120);
            }
        });
        setMinimumSize(new Dimension(1000, 660));
        setSize(1380, 840);
        setLocationRelativeTo(null);
        navigate("Dashboard");
    }

    private void addPage(String key, Page p) {
        pages.put(key, p);
        center.add(p, key);
    }

    public void navigate(String key) {
        if (key.equals("Exit")) {
            exit();
            return;
        }
        current = key;
        pages.get(key).reload();
        cards.show(center, key);
        sidebar.select(key);
    }

    /** Refreshes the page that is currently shown. */
    public void reloadCurrent() {
        pages.get(current).reload();
    }

    public void reloadAll() {
        for (Page p : pages.values()) {
            p.reload();
        }
    }

    private void exit() {
        if (Modal.confirm(this, "Exit application", "Do you really want to close <b>Video Rental Store</b>?",
                "Exit", false)) {
            dispose();
            System.exit(0);
        }
    }
}
