package ui;

import ui.Icons.Ic;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Fixed left navigation with the logo, highlighted current item and a compact (icons only) mode. */
public class Sidebar extends JPanel {

    public static final int WIDE = 256, COMPACT = 82;

    private final List<Item> items = new ArrayList<>();
    private boolean compact;
    private final JComponent logo;
    private final JComponent user;
    private Consumer<String> onSelect;

    public Sidebar(String[][] nav, Consumer<String> onSelect) {
        this.onSelect = onSelect;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setBorder(new EmptyBorder(22, 14, 18, 14));
        logo = new Logo();
        logo.setAlignmentX(LEFT_ALIGNMENT);
        add(logo);
        add(Box.createVerticalStrut(26));
        for (String[] n : nav) {
            if (n[0].equals("Exit")) {
                add(Box.createVerticalGlue());
            }
            Item it = new Item(n[0], n[1], Ic.valueOf(n[2]));
            items.add(it);
            add(it);
            add(Box.createVerticalStrut(5));
        }
        add(Box.createVerticalStrut(10));
        user = new UserCard();
        user.setAlignmentX(LEFT_ALIGNMENT);
        add(user);
    }

    public void setCompact(boolean c) {
        if (compact != c) {
            compact = c;
            setPreferredSize(new Dimension(c ? COMPACT : WIDE, 10));
            revalidate();
            repaint();
        }
    }

    public void select(String key) {
        for (Item i : items) {
            i.selected = i.key.equals(key);
        }
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(compact ? COMPACT : WIDE, 10);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.aa(g0.create());
        g.setColor(Theme.SIDEBAR);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Theme.alpha(Theme.BORDER, 160));
        g.fillRect(getWidth() - 1, 0, 1, getHeight());
        g.dispose();
    }

    /** The painted application logo (also used for the window icon). */
    public static BufferedImage logoImage(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Theme.aa(img.createGraphics());
        g.setPaint(new GradientPaint(0, 0, Theme.PURPLE, size, size, Theme.BLUE));
        g.fill(new RoundRectangle2D.Double(0, 0, size, size, size * 0.3, size * 0.3));
        Icons.paint(g, Ic.PLAY, size * 0.2, size * 0.2, size * 0.6, Color.WHITE);
        g.dispose();
        return img;
    }

    private final class Logo extends JComponent {
        Logo() {
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            setPreferredSize(new Dimension(10, 50));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int x = compact ? (getWidth() - 44) / 2 : 6;
            g.drawImage(logoImage(44), x, 3, null);
            if (!compact) {
                g.setFont(Theme.font(java.awt.Font.BOLD, 16f));
                g.setColor(Theme.TEXT);
                g.drawString("VIDEO RENTAL", 62, 22);
                g.setFont(Theme.font(java.awt.Font.BOLD, 11.5f));
                g.setColor(Theme.GOLD);
                g.drawString("S T O R E", 62, 40);
            }
            g.dispose();
        }
    }

    private final class UserCard extends JComponent {
        UserCard() {
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            setPreferredSize(new Dimension(10, 60));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            if (!compact) {
                g.setColor(Theme.CARD);
                g.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
                g.setColor(Theme.BORDER);
                g.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
            }
            int ax = compact ? (getWidth() - 36) / 2 : 12;
            g.setPaint(new GradientPaint(ax, 12, Theme.GOLD, ax + 36, 48, Theme.AMBER));
            g.fillOval(ax, 12, 36, 36);
            g.setColor(Theme.BG);
            g.setFont(Theme.font(java.awt.Font.BOLD, 15f));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("A", ax + (36 - fm.stringWidth("A")) / 2, 36);
            if (!compact) {
                g.setColor(Theme.TEXT);
                g.setFont(Theme.font(java.awt.Font.BOLD, 13f));
                g.drawString("Admin", ax + 48, 27);
                g.setColor(Theme.MUTED);
                g.setFont(Theme.font(java.awt.Font.PLAIN, 11.5f));
                g.drawString("Store Manager", ax + 48, 43);
            }
            g.dispose();
        }
    }

    private final class Item extends JComponent {
        final String key;
        final String text;
        final Ic ic;
        boolean selected;
        boolean hover;

        Item(String key, String text, Ic ic) {
            this.key = key;
            this.text = text;
            this.ic = ic;
            setAlignmentX(LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(10, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    Sidebar.this.onSelect.accept(key);
                }
            });
            setToolTipText(text);
        }

        @Override
        public String getToolTipText() {
            return compact ? text : null;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int w = getWidth(), h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 14, 14);
            if (selected) {
                g.setPaint(new GradientPaint(0, 0, Theme.alpha(Theme.PURPLE, 200), w, 0, Theme.alpha(Theme.BLUE, 150)));
                g.fill(shape);
            } else if (hover) {
                g.setColor(Theme.alpha(Color.WHITE, 14));
                g.fill(shape);
            }
            Color fg = selected ? Color.WHITE : hover ? Theme.TEXT : Theme.MUTED;
            int ix = compact ? (w - 22) / 2 : 16;
            Icons.paint(g, ic, ix, (h - 22) / 2.0, 22, key.equals("Exit") && !selected ? Theme.mix(Theme.RED, fg, 0.4f) : fg);
            if (!compact) {
                g.setFont(Theme.font(selected ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 14f));
                g.setColor(fg);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(text, 52, (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g.dispose();
        }
    }
}
