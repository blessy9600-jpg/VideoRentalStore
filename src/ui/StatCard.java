package ui;

import ui.Icons.Ic;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/** A statistic tile: label, big gold value, small note and an icon badge. */
public class StatCard extends Ui.Card {

    private String value = "0";
    private String note = "";
    private final String label;

    public StatCard(Ic ic, Color accent, String label) {
        super(new BorderLayout(), 14);
        this.label = label;
        add(new JComponent() {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = Theme.aa(g0.create());
                int w = getWidth();
                int bx = w - 52;
                g.setPaint(new RadialGradientPaint(bx + 26, 26, 54, new float[]{0f, 1f},
                        new Color[]{Theme.alpha(accent, 70), Theme.alpha(accent, 0)}));
                g.fillRect(bx - 28, -28, 108, 108);
                g.setPaint(new GradientPaint(bx, 0, Theme.mix(accent, Color.WHITE, 0.15f), bx + 48, 48, Theme.mix(accent, Theme.BG, 0.35f)));
                g.fill(new RoundRectangle2D.Double(bx, 0, 48, 48, 16, 16));
                Icons.paint(g, ic, bx + 12, 12, 24, Color.WHITE);

                g.setFont(Theme.font(java.awt.Font.BOLD, 12.5f));
                g.setColor(Theme.MUTED);
                g.drawString(StatCard.this.label.toUpperCase(), 2, 18);

                float fs = 32f;
                FontMetrics fm;
                do {
                    g.setFont(Theme.font(java.awt.Font.BOLD, fs));
                    fm = g.getFontMetrics();
                    fs -= 1.5f;
                } while (fm.stringWidth(value) > w - 62 && fs > 18f);
                g.setColor(Theme.GOLD);
                g.drawString(value, 2, 62);

                g.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
                g.setColor(Theme.MUTED);
                g.drawString(note, 2, 86);
                g.dispose();
            }
        }, BorderLayout.CENTER);
        setPreferredSize(new Dimension(220, 134));
    }

    public void set(String value, String note) {
        this.value = value;
        this.note = note;
        repaint();
    }
}
