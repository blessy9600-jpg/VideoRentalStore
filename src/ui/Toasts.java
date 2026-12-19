package ui;

import ui.Icons.Ic;

import java.awt.AlphaComposite;
import java.awt.Color;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.Timer;

/** Small notifications that slide in at the top-right corner and fade away by themselves. */
public final class Toasts {

    public enum Type { SUCCESS, ERROR, WARNING, INFO }

    private static final class Item {
        final Type type;
        final String text;
        final long born = System.currentTimeMillis();

        Item(Type t, String s) {
            type = t;
            text = s;
        }
    }

    private static Layer layer;

    private Toasts() {
    }

    public static void install(JLayeredPane lp) {
        layer = new Layer();
        lp.add(layer, JLayeredPane.POPUP_LAYER);
        lp.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layer.setBounds(0, 0, lp.getWidth(), lp.getHeight());
            }
        });
        layer.setBounds(0, 0, lp.getWidth(), lp.getHeight());
    }

    public static void success(String m) {
        show(Type.SUCCESS, m);
    }

    public static void error(String m) {
        show(Type.ERROR, m);
    }

    public static void warning(String m) {
        show(Type.WARNING, m);
    }

    public static void info(String m) {
        show(Type.INFO, m);
    }

    public static void show(Type t, String m) {
        if (layer != null) {
            layer.add(new Item(t, m));
        }
    }

    private static final class Layer extends JComponent {
        private final List<Item> items = new ArrayList<>();
        private final Timer timer = new Timer(16, e -> tick());

        Layer() {
            setOpaque(false);
        }

        // lets clicks pass through the empty area
        @Override
        public boolean contains(int x, int y) {
            return false;
        }

        void add(Item i) {
            items.add(i);
            if (items.size() > 4) {
                items.remove(0);
            }
            timer.start();
        }

        private void tick() {
            long now = System.currentTimeMillis();
            Iterator<Item> it = items.iterator();
            while (it.hasNext()) {
                if (now - it.next().born > 4200) {
                    it.remove();
                }
            }
            if (items.isEmpty()) {
                timer.stop();
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            long now = System.currentTimeMillis();
            int y = 20;
            g.setFont(Theme.font(java.awt.Font.PLAIN, 13.5f));
            FontMetrics fm = g.getFontMetrics();
            for (Item it : items) {
                long age = now - it.born;
                float in = Math.min(1f, age / 260f);
                float out = age > 3800 ? Math.max(0f, 1f - (age - 3800) / 400f) : 1f;
                float a = Math.min(in, out);
                int w = Math.min(getWidth() - 40, Math.max(300, fm.stringWidth(it.text) + 100));
                int h = 56;
                int slide = (int) ((1 - in) * 40);
                int x = getWidth() - w - 24 + slide;
                Color accent = it.type == Type.SUCCESS ? Theme.GREEN : it.type == Type.ERROR ? Theme.RED
                        : it.type == Type.WARNING ? Theme.AMBER : Theme.BLUE;
                Ic ic = it.type == Type.SUCCESS ? Ic.CHECK : it.type == Type.INFO ? Ic.CLOCK : Ic.ALERT;
                g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, a)));
                for (int k = 0; k < 4; k++) {
                    g.setColor(new Color(0, 0, 0, 40 - k * 9));
                    g.fill(new RoundRectangle2D.Double(x - k, y + 3 - k + k, w + 2 * k, h + 2 * k, 16, 16));
                }
                RoundRectangle2D shape = new RoundRectangle2D.Double(x, y, w, h, 16, 16);
                g.setColor(Theme.CARD2);
                g.fill(shape);
                g.setColor(Theme.alpha(accent, 140));
                g.draw(shape);
                g.setColor(Theme.alpha(accent, 40));
                g.fill(new RoundRectangle2D.Double(x + 12, y + 12, 32, 32, 10, 10));
                Icons.paint(g, ic, x + 18, y + 18, 20, accent);
                g.setColor(Theme.TEXT);
                String text = it.text;
                int max = w - 70;
                while (fm.stringWidth(text) > max && text.length() > 4) {
                    text = text.substring(0, text.length() - 2);
                }
                if (!text.equals(it.text)) {
                    text += "…";
                }
                g.drawString(text, x + 56, y + (h + fm.getAscent() - fm.getDescent()) / 2);
                y += h + 10;
            }
            g.dispose();
        }
    }
}
