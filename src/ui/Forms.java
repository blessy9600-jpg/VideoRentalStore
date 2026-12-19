package ui;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Tiny helper for neat two-column forms (label above field, equal spacing). */
public final class Forms {

    private Forms() {
    }

    public static JPanel panel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    public static void add(JPanel p, String label, JComponent field, int col, int row, int span) {
        JPanel cell = Ui.transparent(new java.awt.BorderLayout());
        cell.add(Ui.caption(label), java.awt.BorderLayout.NORTH);
        cell.add(field, java.awt.BorderLayout.CENTER);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = col;
        c.gridy = row;
        c.gridwidth = span;
        c.weightx = span;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, col > 0 ? 8 : 0, 14, col + span < 2 && span == 1 ? 8 : 0);
        p.add(cell, c);
    }

    public static int intOf(String s, String what, int min, int max) {
        try {
            int v = Integer.parseInt(s.trim());
            if (v < min || v > max) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid " + what + " (" + min + " to " + max + ").");
        }
    }

    public static double moneyOf(String s, String what) {
        try {
            double v = Double.parseDouble(s.trim());
            if (v < 0 || Double.isNaN(v)) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid " + what + ".");
        }
    }
}
