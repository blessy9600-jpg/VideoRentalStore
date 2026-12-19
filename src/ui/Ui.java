package ui;

import ui.Icons.Ic;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.LayoutManager2;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.JList;
import javax.swing.ComboBoxEditor;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;

/** Reusable, custom-painted Swing components for the dark cinema theme. */
public final class Ui {

    private Ui() {
    }

    /* ------------------------------------------------------------------ labels */

    public static JLabel label(String text, float size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }

    public static JPanel transparent(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    /* ------------------------------------------------------------------ button */

    public enum Kind { PRIMARY, SECONDARY, DANGER, SUCCESS, GHOST }

    public static class Btn extends JButton {
        private final Kind kind;
        private final Ic ic;
        private String idleText;
        private float hover;
        private final Timer timer;
        private boolean hovering;
        private boolean busy;
        private float spin;

        public Btn(String text, Ic ic, Kind kind) {
            super(text);
            this.idleText = text;
            this.ic = ic;
            this.kind = kind;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setForeground(Theme.TEXT);
            setFont(Theme.font(java.awt.Font.BOLD, 13f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(0, 0, 0, 0));
            timer = new Timer(16, e -> {
                float target = hovering && isEnabled() ? 1f : 0f;
                hover += (target - hover) * 0.28f;
                if (busy) {
                    spin += 14f;
                }
                if (!busy && Math.abs(target - hover) < 0.02f) {
                    hover = target;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    timer.start();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    timer.start();
                }
            });
        }

        @Override
        public void setText(String t) {
            super.setText(t);
            if (!busy) {
                idleText = t;
            }
        }

        public void setBusy(boolean b, String busyText) {
            busy = b;
            setEnabled(!b);
            setText(b ? busyText : idleText);
            if (b) {
                timer.start();
            }
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            boolean hasText = getText() != null && !getText().isEmpty();
            int w = 36 + (ic != null || busy ? 18 + (hasText ? 8 : 0) : 0) + (hasText ? fm.stringWidth(getText()) : 0);
            if (!hasText) {
                w = 40;
            }
            return new Dimension(w, 40);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int w = getWidth(), h = getHeight();
            float t = hover;
            boolean en = isEnabled() || busy;
            RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 14, 14);
            if (!en) {
                g.setComposite(AlphaComposite.SrcOver.derive(0.45f));
            }
            switch (kind) {
                case PRIMARY:
                    if (en) {
                        g.setColor(Theme.alpha(Theme.PURPLE, (int) (30 + 40 * t)));
                        g.fill(new RoundRectangle2D.Double(2, 4, w - 5, h - 3, 14, 14));
                    }
                    g.setPaint(new GradientPaint(0, 0, Theme.mix(Theme.PURPLE, Color.WHITE, 0.10f * t),
                            w, h, Theme.mix(Theme.BLUE, Color.WHITE, 0.12f * t)));
                    g.fill(shape);
                    break;
                case SECONDARY:
                    g.setColor(Theme.mix(Theme.CARD2, Theme.BORDER, t));
                    g.fill(shape);
                    g.setColor(Theme.mix(Theme.BORDER, Theme.PURPLE, t));
                    g.draw(shape);
                    break;
                case DANGER:
                    g.setColor(Theme.mix(new Color(0xDC2626), new Color(0xF87171), t));
                    g.fill(shape);
                    break;
                case SUCCESS:
                    g.setColor(Theme.mix(new Color(0x16A34A), new Color(0x4ADE80), t * 0.8f));
                    g.fill(shape);
                    break;
                default:
                    g.setColor(Theme.alpha(Color.WHITE, (int) (22 * t)));
                    g.fill(shape);
                    break;
            }
            FontMetrics fm = g.getFontMetrics(getFont());
            String text = getText() == null ? "" : getText();
            boolean hasIcon = ic != null || busy;
            int iconW = hasIcon ? 18 : 0;
            int gap = hasIcon && !text.isEmpty() ? 8 : 0;
            int total = iconW + gap + fm.stringWidth(text);
            int x = (w - total) / 2;
            Color fg = kind == Kind.GHOST || kind == Kind.SECONDARY ? Theme.TEXT : Color.WHITE;
            if (hasIcon) {
                if (busy) {
                    g.setColor(fg);
                    g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(new Arc2D.Double(x + 2, (h - 14) / 2.0, 14, 14, -spin, 270, Arc2D.OPEN));
                } else {
                    Icons.paint(g, ic, x, (h - 18) / 2.0, 18, fg);
                }
            }
            g.setColor(fg);
            g.setFont(getFont());
            g.drawString(text, x + iconW + gap, (h + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }

    /* --------------------------------------------------------------- text field */

    public static class Field extends JTextField {
        private final String placeholder;
        private final Ic icon;
        private boolean error;

        public Field(String placeholder, Ic icon) {
            this.placeholder = placeholder;
            this.icon = icon;
            setOpaque(false);
            setBorder(new EmptyBorder(0, icon != null ? 42 : 14, 0, 14));
            setForeground(Theme.TEXT);
            setCaretColor(Theme.TEXT);
            setSelectionColor(Theme.alpha(Theme.PURPLE, 150));
            setSelectedTextColor(Color.WHITE);
            setFont(Theme.font(java.awt.Font.PLAIN, 14f));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
            getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    if (error) {
                        error = false;
                        repaint();
                    }
                }

                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    insertUpdate(e);
                }

                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                }
            });
        }

        public void setError(boolean e) {
            error = e;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width, 120), 42);
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(60, 42);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, 42);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int w = getWidth(), h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, 12, 12);
            g.setColor(Theme.CARD2);
            g.fill(shape);
            g.setColor(error ? Theme.RED : isFocusOwner() ? Theme.PURPLE : Theme.BORDER);
            g.setStroke(new BasicStroke(isFocusOwner() || error ? 1.6f : 1f));
            g.draw(shape);
            if (icon != null) {
                Icons.paint(g, icon, 14, (h - 18) / 2.0, 18, isFocusOwner() ? Theme.PURPLE : Theme.MUTED);
            }
            if (getText().isEmpty() && placeholder != null) {
                g.setFont(getFont());
                g.setColor(Theme.DIM);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(placeholder, getInsets().left, (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /* ----------------------------------------------------------------- combo box */

    public static class Combo<E> extends JComboBox<E> {
        public Combo() {
            setUI(new ComboUI());
            setOpaque(false);
            setForeground(Theme.TEXT);
            setFont(Theme.font(java.awt.Font.PLAIN, 14f));
            setRenderer(new Rend<E>());
            setMaximumRowCount(8);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width + 20, 140), 42);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, 42);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int w = getWidth(), h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, 12, 12);
            g.setColor(Theme.CARD2);
            g.fill(shape);
            g.setColor(isPopupVisible() ? Theme.PURPLE : Theme.BORDER);
            g.draw(shape);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    private static class Rend<E> extends JLabel implements ListCellRenderer<E> {
        Rend() {
            setFont(Theme.font(java.awt.Font.PLAIN, 14f));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends E> list, E value, int index,
                                                      boolean selected, boolean focus) {
            setText(value == null ? "" : value.toString());
            if (index < 0) {
                setOpaque(false);
                setForeground(Theme.TEXT);
                setBorder(new EmptyBorder(0, 14, 0, 0));
            } else {
                setOpaque(true);
                setBackground(selected ? Theme.alpha(Theme.PURPLE, 90) .brighter() : Theme.CARD2);
                setBackground(selected ? Theme.mix(Theme.CARD2, Theme.PURPLE, 0.55f) : Theme.CARD2);
                setForeground(Theme.TEXT);
                setBorder(new EmptyBorder(9, 14, 9, 14));
            }
            return this;
        }
    }

    private static class ComboUI extends BasicComboBoxUI {
        @Override
        protected javax.swing.JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = Theme.aa(g0.create());
                    g.setColor(Theme.MUTED);
                    g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g.dispose();
                }
            };
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusable(false);
            b.setPreferredSize(new Dimension(34, 30));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            if (comboBox.isEditable()) {
                return;
            }
            super.paintCurrentValue(g, bounds, false);
        }

        @Override
        protected ComboBoxEditor createEditor() {
            return new BasicComboBoxEditor.UIResource() {
                {
                    editor.setOpaque(false);
                    editor.setBorder(new EmptyBorder(0, 14, 0, 0));
                    editor.setForeground(Theme.TEXT);
                    editor.setFont(Theme.font(java.awt.Font.PLAIN, 14f));
                    ((JTextField) editor).setCaretColor(Theme.TEXT);
                }
            };
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup p = new BasicComboPopup(comboBox) {
                @Override
                protected JScrollPane createScroller() {
                    JScrollPane sp = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
                    sp.setBorder(BorderFactory.createEmptyBorder());
                    sp.getViewport().setBackground(Theme.CARD2);
                    sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
                    sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
                    sp.getVerticalScrollBar().setBackground(Theme.CARD2);
                    return sp;
                }
            };
            p.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            p.getList().setBackground(Theme.CARD2);
            return p;
        }
    }

    /* --------------------------------------------------------------- scrollbars */

    public static class SlimScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = Theme.alpha(Color.WHITE, 40);
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int o) {
            return zero();
        }

        @Override
        protected JButton createIncreaseButton(int o) {
            return zero();
        }

        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        }

        @Override
        protected void paintThumb(Graphics g0, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g = Theme.aa(g0.create());
            g.setColor(isThumbRollover() ? Theme.alpha(Color.WHITE, 85) : thumbColor);
            boolean vert = scrollbar.getOrientation() == JScrollBar.VERTICAL;
            if (vert) {
                g.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            } else {
                g.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            }
            g.dispose();
        }
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getHorizontalScrollBar().setOpaque(false);
        sp.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JPanel() {
            {
                setOpaque(false);
            }
        });
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    /* --------------------------------------------------------------------- card */

    public static class Card extends JPanel {
        private final int arc;
        private Color fill = Theme.CARD;

        public Card(LayoutManager lm, int pad) {
            super(lm);
            this.arc = 20;
            setOpaque(false);
            setBorder(new EmptyBorder(pad + 2, pad + 3, pad + 6, pad + 3));
        }

        public Card fill(Color c) {
            fill = c;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int w = getWidth(), h = getHeight();
            for (int i = 0; i < 5; i++) {
                g.setColor(new Color(0, 0, 0, 26 - i * 5));
                g.fill(new RoundRectangle2D.Double(3 - i * 0.6, 3 + i, w - 6 + i * 1.2, h - 8 + i * 0.6, arc + i, arc + i));
            }
            RoundRectangle2D shape = new RoundRectangle2D.Double(3, 2, w - 7, h - 8, arc, arc);
            g.setColor(fill);
            g.fill(shape);
            g.setColor(Theme.alpha(Theme.BORDER, 150));
            g.draw(shape);
            g.dispose();
        }
    }

    /* --------------------------------------------------------- responsive grid */

    /** Lays children out in as many equal columns as fit (each at least minCol wide); wraps to new rows. */
    public static class ResponsiveGrid implements LayoutManager2 {
        private final int minCol;
        private final int gap;
        private final int maxCols;

        public ResponsiveGrid(int minCol, int gap, int maxCols) {
            this.minCol = minCol;
            this.gap = gap;
            this.maxCols = maxCols;
        }

        private int cols(Container p, int width) {
            int n = 0;
            for (Component c : p.getComponents()) {
                if (c.isVisible()) {
                    n++;
                }
            }
            if (n == 0) {
                return 1;
            }
            int fit = Math.max(1, (width + gap) / (minCol + gap));
            int c = Math.max(1, Math.min(Math.min(n, maxCols), fit));
            if (c < n && c < maxCols) {
                return c;
            }
            // avoid a lonely last card (e.g. 3 + 1): prefer a column count that divides evenly
            if (c < n) {
                for (int k = c; k >= 2; k--) {
                    if (n % k == 0) {
                        return k;
                    }
                }
            }
            return c;
        }

        private int[] rowHeights(Container p, int cols, int colW) {
            java.util.List<Integer> rows = new java.util.ArrayList<>();
            int i = 0, cur = 0;
            for (Component c : p.getComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                cur = Math.max(cur, c.getPreferredSize().height);
                if (++i % cols == 0) {
                    rows.add(cur);
                    cur = 0;
                }
            }
            if (i % cols != 0) {
                rows.add(cur);
            }
            int[] r = new int[rows.size()];
            for (int k = 0; k < r.length; k++) {
                r[k] = rows.get(k);
            }
            return r;
        }

        @Override
        public Dimension preferredLayoutSize(Container p) {
            Insets in = p.getInsets();
            int width = p.getWidth() - in.left - in.right;
            if (width <= 0) {
                width = minCol * Math.min(maxCols, Math.max(1, p.getComponentCount())) + gap * 3;
            }
            int cols = cols(p, width);
            int colW = (width - gap * (cols - 1)) / cols;
            int[] rows = rowHeights(p, cols, colW);
            int h = 0;
            for (int r : rows) {
                h += r;
            }
            h += gap * Math.max(0, rows.length - 1);
            return new Dimension(width + in.left + in.right, h + in.top + in.bottom);
        }

        @Override
        public Dimension minimumLayoutSize(Container p) {
            Insets in = p.getInsets();
            return new Dimension(minCol + in.left + in.right, 10);
        }

        @Override
        public void layoutContainer(Container p) {
            Insets in = p.getInsets();
            int width = p.getWidth() - in.left - in.right;
            int cols = cols(p, width);
            int colW = (width - gap * (cols - 1)) / cols;
            int[] rows = rowHeights(p, cols, colW);
            int i = 0, y = in.top;
            for (Component c : p.getComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                int row = i / cols, col = i % cols;
                if (col == 0 && row > 0) {
                    y += rows[row - 1] + gap;
                }
                c.setBounds(in.left + col * (colW + gap), y, colW, rows[row]);
                i++;
            }
        }

        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        @Override
        public void addLayoutComponent(Component comp, Object constraints) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }

        @Override
        public Dimension maximumLayoutSize(Container target) {
            return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
        }

        @Override
        public float getLayoutAlignmentX(Container target) {
            return 0f;
        }

        @Override
        public float getLayoutAlignmentY(Container target) {
            return 0f;
        }

        @Override
        public void invalidateLayout(Container target) {
        }
    }

    /** A vertically scrolling page body that always follows the window width. */
    public static class ScrollPanel extends JPanel implements Scrollable {
        public ScrollPanel() {
            setOpaque(false);
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    revalidate();
                }
            });
        }

        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 24;
        }

        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return 120;
        }

        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** Container that revalidates itself whenever its width changes (needed by ResponsiveGrid). */
    public static JPanel grid(int minCol, int gap, int maxCols) {
        JPanel p = new JPanel(new ResponsiveGrid(minCol, gap, maxCols));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.addComponentListener(new ComponentAdapter() {
            private int last = -1;

            @Override
            public void componentResized(ComponentEvent e) {
                if (p.getWidth() != last) {
                    last = p.getWidth();
                    p.revalidate();
                }
            }
        });
        return p;
    }

    /* ------------------------------------------------------------ pill / badge */

    /** Paints a rounded pill with text; returns the pill width. */
    public static int paintPill(Graphics2D g, String text, Color color, int x, int y, int h, java.awt.Font font) {
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 22;
        g.setColor(Theme.alpha(color, 38));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
        g.setColor(Theme.alpha(color, 120));
        g.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, h, h));
        g.setColor(Theme.mix(color, Color.WHITE, 0.25f));
        g.drawString(text, x + 11, y + (h + fm.getAscent() - fm.getDescent()) / 2);
        return w;
    }

    /** Segmented toggle (e.g. "Current / History"). */
    public static class Segmented extends JPanel {
        private final String[] labels;
        private int selected;
        private final java.util.List<Runnable> listeners = new java.util.ArrayList<>();

        public Segmented(String... labels) {
            this.labels = labels;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int x = 4;
                    FontMetrics fm = getFontMetrics(Theme.font(java.awt.Font.BOLD, 13f));
                    for (int i = 0; i < Segmented.this.labels.length; i++) {
                        int w = fm.stringWidth(Segmented.this.labels[i]) + 32;
                        if (e.getX() >= x && e.getX() < x + w) {
                            setSelected(i);
                            return;
                        }
                        x += w;
                    }
                }
            });
        }

        public void onChange(Runnable r) {
            listeners.add(r);
        }

        public int getSelected() {
            return selected;
        }

        public void setSelected(int i) {
            if (i != selected) {
                selected = i;
                repaint();
                for (Runnable r : listeners) {
                    r.run();
                }
            }
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(Theme.font(java.awt.Font.BOLD, 13f));
            int w = 8;
            for (String l : labels) {
                w += fm.stringWidth(l) + 32;
            }
            return new Dimension(w, 42);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            g.setColor(Theme.CARD2);
            g.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
            g.setFont(Theme.font(java.awt.Font.BOLD, 13f));
            FontMetrics fm = g.getFontMetrics();
            int x = 4;
            for (int i = 0; i < labels.length; i++) {
                int w = fm.stringWidth(labels[i]) + 32;
                if (i == selected) {
                    g.setPaint(new GradientPaint(x, 0, Theme.PURPLE, x + w, 0, Theme.BLUE));
                    g.fill(new RoundRectangle2D.Double(x, 4, w, getHeight() - 9, 11, 11));
                }
                g.setColor(i == selected ? Color.WHITE : Theme.MUTED);
                g.drawString(labels[i], x + 16, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                x += w;
            }
            g.dispose();
        }
    }

    /** Small horizontal progress bar. */
    public static void paintBar(Graphics2D g, int x, int y, int w, int h, double frac, Color color) {
        g.setColor(Theme.alpha(Color.WHITE, 18));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
        int fw = (int) Math.round(w * Math.max(0, Math.min(1, frac)));
        if (fw > 0) {
            g.setPaint(new GradientPaint(x, y, color, x + w, y, Theme.mix(color, Color.WHITE, 0.25f)));
            g.fill(new RoundRectangle2D.Double(x, y, Math.max(fw, h), h, h, h));
        }
    }

    /** Right-aligned icon used for form labels. */
    public static JLabel caption(String text) {
        JLabel l = label(text, 12f, java.awt.Font.BOLD, Theme.MUTED);
        l.setBorder(new EmptyBorder(0, 2, 5, 0));
        l.setHorizontalAlignment(SwingConstants.LEFT);
        return l;
    }
}
