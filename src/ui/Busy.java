package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.MouseAdapter;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.Timer;

/** Full-window loading overlay (used as the frame's glass pane). It appears only if work takes a moment. */
public final class Busy extends JComponent {

    private static Busy instance;
    private int count;
    private String message = "Loading...";
    private float angle;
    private final Timer spin = new Timer(16, e -> {
        angle += 9f;
        repaint();
    });
    private final Timer delay = new Timer(140, e -> {
        if (count > 0) {
            setVisible(true);
            spin.start();
        }
    });

    private Busy() {
        setOpaque(false);
        delay.setRepeats(false);
        addMouseListener(new MouseAdapter() {
        });
        addMouseMotionListener(new MouseAdapter() {
        });
        addKeyListener(new KeyAdapter() {
        });
    }

    public static Busy get() {
        if (instance == null) {
            instance = new Busy();
        }
        return instance;
    }

    public static void begin(String msg) {
        Busy b = get();
        b.message = msg;
        if (b.count++ == 0) {
            b.delay.restart();
        }
    }

    public static void end() {
        Busy b = get();
        if (b.count > 0 && --b.count == 0) {
            b.delay.stop();
            b.spin.stop();
            b.setVisible(false);
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.aa(g0.create());
        g.setColor(new Color(5, 8, 20, 150));
        g.fillRect(0, 0, getWidth(), getHeight());
        int w = 220, h = 130, x = (getWidth() - w) / 2, y = (getHeight() - h) / 2;
        RoundRectangle2D box = new RoundRectangle2D.Double(x, y, w, h, 22, 22);
        g.setColor(Theme.CARD2);
        g.fill(box);
        g.setColor(Theme.BORDER);
        g.draw(box);
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Theme.alpha(Color.WHITE, 22));
        g.draw(new Arc2D.Double(x + w / 2.0 - 18, y + 24, 36, 36, 0, 360, Arc2D.OPEN));
        g.setPaint(new java.awt.GradientPaint(x, y, Theme.PURPLE, x + w, y + h, Theme.BLUE));
        g.draw(new Arc2D.Double(x + w / 2.0 - 18, y + 24, 36, 36, -angle, 100, Arc2D.OPEN));
        g.setFont(Theme.font(java.awt.Font.BOLD, 13.5f));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Theme.TEXT);
        g.drawString(message, x + (w - fm.stringWidth(message)) / 2, y + 100);
        g.dispose();
    }
}
