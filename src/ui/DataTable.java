package ui;

import ui.Icons.Ic;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;

import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;

/** Modern borderless table: avatars, status badges, stock bars, hover rows and icon buttons inside the rows. */
public class DataTable extends JTable {

    /* ----------------------------------------------------------- cell value types */

    public static final class Title implements Comparable<Title> {
        final String text;
        final Color color;

        public Title(String text) {
            this.text = text;
            this.color = Theme.colorFor(text);
        }

        public int compareTo(Title o) {
            return text.compareToIgnoreCase(o.text);
        }

        @Override
        public String toString() {
            return text;
        }
    }

    public static final class Badge implements Comparable<Badge> {
        final String text;
        final Color color;

        public Badge(String text, Color color) {
            this.text = text;
            this.color = color;
        }

        public int compareTo(Badge o) {
            return text.compareTo(o.text);
        }

        @Override
        public String toString() {
            return text;
        }
    }

    public static final class Chip implements Comparable<Chip> {
        final String text;

        public Chip(String text) {
            this.text = text == null ? "" : text;
        }

        public int compareTo(Chip o) {
            return text.compareToIgnoreCase(o.text);
        }

        @Override
        public String toString() {
            return text;
        }
    }

    public static final class Money implements Comparable<Money> {
        final double value;
        final Color color;

        public Money(double value) {
            this(value, Theme.GOLD);
        }

        public Money(double value, Color color) {
            this.value = value;
            this.color = color;
        }

        public int compareTo(Money o) {
            return Double.compare(value, o.value);
        }

        @Override
        public String toString() {
            return String.format("Rs. %.2f", value);
        }
    }

    public static final class Stock implements Comparable<Stock> {
        final int available, total;

        public Stock(int available, int total) {
            this.available = available;
            this.total = total;
        }

        public int compareTo(Stock o) {
            return Integer.compare(available, o.available);
        }

        @Override
        public String toString() {
            return available + " / " + total;
        }
    }

    public static final class Actions {
        final Ic[] ics;
        final Color[] cols;
        final String[] tips;
        String label;
        boolean enabled = true;

        public Actions(Ic[] ics, Color[] cols, String[] tips) {
            this.ics = ics;
            this.cols = cols;
            this.tips = tips;
        }

        /** A single labelled pill button, e.g. "Mark as Paid". */
        public static Actions pill(String label, Ic ic, Color color, boolean enabled) {
            Actions a = new Actions(new Ic[]{ic}, new Color[]{color}, new String[]{label});
            a.label = label;
            a.enabled = enabled;
            return a;
        }

        @Override
        public String toString() {
            return "";
        }
    }

    public interface ActionHandler {
        void onAction(int modelRow, int actionIndex);
    }

    /* ---------------------------------------------------------------------- table */

    private static final int BTN = 32, GAP = 6, PAD = 10;
    private static final FontMetrics PILL_FM = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)
            .createGraphics().getFontMetrics(Theme.font(java.awt.Font.BOLD, 12.5f));

    private final DefaultTableModel model;
    private ActionHandler handler;
    private int hoverRow = -1;
    private int hoverActRow = -1, hoverActIdx = -1;
    private String emptyText = "No records found";
    private final CellView cell = new CellView();

    public DataTable(String... columns) {
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        setModel(model);
        setOpaque(false);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setRowHeight(50);
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setAutoResizeMode(AUTO_RESIZE_ALL_COLUMNS);
        setFocusable(false);
        setDefaultRenderer(Object.class, cell);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setPreferredSize(new Dimension(10, 42));
        getTableHeader().setOpaque(false);
        getTableHeader().setDefaultRenderer(new HeaderRenderer());
        getTableHeader().setResizingAllowed(false);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        for (int i = 0; i < columns.length; i++) {
            if (columns[i].isEmpty() || columns[i].equals("Actions")) {
                sorter.setSortable(i, false);
            }
            sorter.setComparator(i, DataTable::compare);
        }
        setRowSorter(sorter);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = rowAtPoint(e.getPoint());
                if (r != hoverRow) {
                    hoverRow = r;
                    repaint();
                }
                int[] a = actionAt(e.getPoint());
                int nr = a == null ? -1 : a[0], ni = a == null ? -1 : a[1];
                if (nr != hoverActRow || ni != hoverActIdx) {
                    hoverActRow = nr;
                    hoverActIdx = ni;
                    repaint();
                }
                setCursor(Cursor.getPredefinedCursor(a != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow = -1;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int[] hit = actionAt(e.getPoint());
                if (hit != null && handler != null) {
                    int mr = convertRowIndexToModel(hit[0]);
                    setRowSelectionInterval(hit[0], hit[0]);
                    handler.onAction(mr, hit[1]);
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int compare(Object a, Object b) {
        if (a instanceof Comparable && b != null && a.getClass() == b.getClass()) {
            return ((Comparable) a).compareTo(b);
        }
        return String.valueOf(a).compareToIgnoreCase(String.valueOf(b));
    }

    public void setActionHandler(ActionHandler h) {
        handler = h;
    }

    public void setEmptyText(String t) {
        emptyText = t;
    }

    /** Relative column widths (e.g. 1, 4, 2) - the table scales them to its width. */
    public void setWeights(int... w) {
        for (int i = 0; i < w.length && i < getColumnCount(); i++) {
            TableColumn c = getColumnModel().getColumn(i);
            c.setPreferredWidth(w[i] * 20);
            c.setMinWidth(Math.min(w[i] * 8, 90));
        }
    }

    public void setRows(List<Object[]> rows) {
        int selId = selectedId();
        clearSelection();
        getSelectionModel().setAnchorSelectionIndex(-1);
        getSelectionModel().setLeadSelectionIndex(-1);
        model.setRowCount(0);
        for (Object[] r : rows) {
            model.addRow(r);
        }
        if (selId >= 0) {
            for (int v = 0; v < getRowCount(); v++) {
                Object id = getValueAt(v, 0);
                if (id instanceof Number && ((Number) id).intValue() == selId) {
                    setRowSelectionInterval(v, v);
                    break;
                }
            }
        }
    }

    /** Value in column 0 (the record ID) of the selected row, or -1. */
    public int selectedId() {
        int r = getSelectedRow();
        if (r < 0) {
            return -1;
        }
        Object v = model.getValueAt(convertRowIndexToModel(r), 0);
        return v instanceof Number ? ((Number) v).intValue() : -1;
    }

    public int idAtModelRow(int row) {
        Object v = model.getValueAt(row, 0);
        return v instanceof Number ? ((Number) v).intValue() : -1;
    }

    /** Scrolling wrapper for full pages. */
    public JScrollPane scrollPane() {
        JScrollPane sp = Ui.scroll(this);
        sp.setColumnHeaderView(getTableHeader());
        sp.getColumnHeader().setOpaque(false);
        return sp;
    }

    /** Non-scrolling wrapper (header + rows) for tables embedded in dashboard cards. */
    public JPanel fitPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(getTableHeader(), BorderLayout.NORTH);
        p.add(this, BorderLayout.CENTER);
        return p;
    }

    private Object[] actionTarget(Point p) {
        int r = rowAtPoint(p), c = columnAtPoint(p);
        if (r < 0 || c < 0) {
            return null;
        }
        Object v = getValueAt(r, c);
        if (v instanceof Actions) {
            return new Object[]{r, c, v};
        }
        return null;
    }

    private int[] actionAt(Point p) {
        Object[] t = actionTarget(p);
        if (t == null) {
            return null;
        }
        Actions a = (Actions) t[2];
        if (!a.enabled) {
            return null;
        }
        Rectangle cellRect = getCellRect((Integer) t[0], (Integer) t[1], false);
        if (a.label != null) {
            int w = pillWidth(a);
            Rectangle rr = new Rectangle(cellRect.x + PAD, cellRect.y + (cellRect.height - 30) / 2, w, 30);
            return rr.contains(p) ? new int[]{(Integer) t[0], 0} : null;
        }
        for (int i = 0; i < a.ics.length; i++) {
            Rectangle rr = new Rectangle(cellRect.x + PAD + i * (BTN + GAP), cellRect.y + (cellRect.height - BTN) / 2, BTN, BTN);
            if (rr.contains(p)) {
                return new int[]{(Integer) t[0], i};
            }
        }
        return null;
    }

    private static int pillWidth(Actions a) {
        return PILL_FM.stringWidth(a.label) + 52;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Object[] t = actionTarget(e.getPoint());
        if (t == null) {
            return null;
        }
        Actions a = (Actions) t[2];
        int[] hit = actionAt(e.getPoint());
        return hit == null || a.label != null ? null : a.tips[hit[1]];
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0) {
            Graphics2D g2 = Theme.aa(g.create());
            int cx = getWidth() / 2, cy = Math.max(70, Math.min(getHeight() / 2, 150));
            Icons.paint(g2, Ic.FILM, cx - 22, cy - 50, 44, Theme.alpha(Theme.MUTED, 110));
            g2.setFont(Theme.font(java.awt.Font.PLAIN, 14f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.MUTED);
            g2.drawString(emptyText, cx - fm.stringWidth(emptyText) / 2, cy + 20);
            g2.dispose();
        }
    }

    /* ----------------------------------------------------------------- renderers */

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            JComponent c = new JComponent() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = Theme.aa(g0.create());
                    g.setColor(Theme.alpha(Color.WHITE, 8));
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setFont(Theme.font(java.awt.Font.BOLD, 11.5f));
                    g.setColor(Theme.MUTED);
                    String s = String.valueOf(v).toUpperCase();
                    FontMetrics fm = g.getFontMetrics();
                    g.drawString(s, 14, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                    RowSorter<?> rs = t.getRowSorter();
                    if (rs != null && !rs.getSortKeys().isEmpty() && rs.getSortKeys().get(0).getColumn() == t.convertColumnIndexToModel(col)) {
                        boolean asc = rs.getSortKeys().get(0).getSortOrder() == SortOrder.ASCENDING;
                        int x = 14 + fm.stringWidth(s) + 8, y = getHeight() / 2;
                        g.setColor(Theme.PURPLE);
                        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        if (asc) {
                            g.drawLine(x, y + 2, x + 4, y - 2);
                            g.drawLine(x + 4, y - 2, x + 8, y + 2);
                        } else {
                            g.drawLine(x, y - 2, x + 4, y + 2);
                            g.drawLine(x + 4, y + 2, x + 8, y - 2);
                        }
                    }
                    g.dispose();
                }
            };
            c.setPreferredSize(new Dimension(10, 42));
            return c;
        }
    }

    private final class CellView extends JComponent implements TableCellRenderer {
        private Object value;
        private boolean selected;
        private boolean hover;
        private int row;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            value = v;
            selected = sel;
            row = r;
            hover = r == hoverRow;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Theme.aa(g0.create());
            int w = getWidth(), h = getHeight();
            if (selected) {
                g.setColor(Theme.alpha(Theme.PURPLE, 46));
                g.fillRect(0, 0, w, h);
            } else if (hover) {
                g.setColor(Theme.alpha(Color.WHITE, 12));
                g.fillRect(0, 0, w, h);
            } else if (row % 2 == 1) {
                g.setColor(Theme.alpha(Color.WHITE, 5));
                g.fillRect(0, 0, w, h);
            }
            g.setColor(Theme.alpha(Color.WHITE, 10));
            g.drawLine(0, h - 1, w, h - 1);

            if (value instanceof Title) {
                Title t = (Title) value;
                int s = 32;
                int y = (h - s) / 2;
                g.setPaint(new GradientPaint(14, y, t.color, 14 + s, y + s, Theme.mix(t.color, Theme.BLUE, 0.5f)));
                g.fill(new RoundRectangle2D.Double(14, y, s, s, 10, 10));
                g.setFont(Theme.font(java.awt.Font.BOLD, 14f));
                FontMetrics fm = g.getFontMetrics();
                String ini = t.text.isEmpty() ? "?" : t.text.substring(0, 1).toUpperCase();
                g.setColor(Color.WHITE);
                g.drawString(ini, 14 + (s - fm.stringWidth(ini)) / 2, y + (s + fm.getAscent() - fm.getDescent()) / 2);
                text(g, t.text, 14 + s + 12, w - 14 - s - 20, true, Theme.TEXT);
            } else if (value instanceof Badge) {
                Badge b = (Badge) value;
                Ui.paintPill(g, b.text, b.color, 12, (h - 26) / 2, 26, Theme.font(java.awt.Font.BOLD, 12f));
            } else if (value instanceof Chip) {
                Chip c = (Chip) value;
                if (!c.text.isEmpty()) {
                    Ui.paintPill(g, c.text, Theme.colorFor(c.text), 12, (h - 26) / 2, 26, Theme.font(java.awt.Font.PLAIN, 12f));
                }
            } else if (value instanceof Money) {
                Money m = (Money) value;
                text(g, m.toString(), 14, w - 20, true, m.color);
            } else if (value instanceof Stock) {
                Stock s = (Stock) value;
                Color c = s.available == 0 ? Theme.RED : s.available * 3 <= s.total ? Theme.AMBER : Theme.GREEN;
                g.setFont(Theme.font(java.awt.Font.BOLD, 13f));
                FontMetrics fm = g.getFontMetrics();
                String txt = s.toString();
                g.setColor(c);
                g.drawString(txt, 14, (h + fm.getAscent() - fm.getDescent()) / 2);
                int bx = 14 + fm.stringWidth(txt) + 10;
                int bw = Math.max(0, Math.min(90, w - bx - 14));
                if (bw > 20) {
                    Ui.paintBar(g, bx, h / 2 - 3, bw, 6, s.total == 0 ? 0 : (double) s.available / s.total, c);
                }
            } else if (value instanceof Actions) {
                paintActions(g, (Actions) value, h);
            } else {
                text(g, value == null ? "" : value.toString(), 14, w - 24, false, Theme.TEXT);
            }
            g.dispose();
        }

        private void text(Graphics2D g, String s, int x, int maxW, boolean bold, Color c) {
            g.setFont(Theme.font(bold ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 13.5f));
            FontMetrics fm = g.getFontMetrics();
            if (fm.stringWidth(s) > maxW) {
                while (s.length() > 1 && fm.stringWidth(s + "…") > maxW) {
                    s = s.substring(0, s.length() - 1);
                }
                s += "…";
            }
            g.setColor(c);
            g.drawString(s, x, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        }

        private void paintActions(Graphics2D g, Actions a, int h) {
            if (a.label != null) {
                int w = pillWidth(a);
                int y = (h - 30) / 2;
                Color c = a.cols[0];
                if (a.enabled) {
                    g.setPaint(new GradientPaint(PAD, y, c, PAD + w, y, Theme.mix(c, Theme.BLUE, 0.4f)));
                } else {
                    g.setColor(Theme.alpha(Color.WHITE, 16));
                }
                g.fill(new RoundRectangle2D.Double(PAD, y, w, 30, 30, 30));
                Color fg = a.enabled ? Color.WHITE : Theme.DIM;
                Icons.paint(g, a.ics[0], PAD + 12, y + 7, 16, fg);
                g.setFont(Theme.font(java.awt.Font.BOLD, 12.5f));
                g.setColor(fg);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(a.label, PAD + 34, y + (30 + fm.getAscent() - fm.getDescent()) / 2);
                return;
            }
            for (int i = 0; i < a.ics.length; i++) {
                int x = PAD + i * (BTN + GAP), y = (h - BTN) / 2;
                boolean over = row == hoverActRow && i == hoverActIdx;
                Color c = a.cols[i];
                g.setColor(Theme.alpha(c, over ? 80 : 28));
                g.fill(new RoundRectangle2D.Double(x, y, BTN, BTN, 10, 10));
                Icons.paint(g, a.ics[i], x + 8, y + 8, 16, a.enabled ? Theme.mix(c, Color.WHITE, 0.3f) : Theme.DIM);
            }
        }
    }
}
