package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Colours, fonts and small painting helpers shared by the whole interface (modern cinema dark theme). */
public final class Theme {

    private Theme() {
    }

    // Surfaces
    public static final Color BG = new Color(0x0A0F1F);        // window background (dark navy)
    public static final Color SIDEBAR = new Color(0x0D1326);
    public static final Color CARD = new Color(0x141B35);
    public static final Color CARD2 = new Color(0x1B2444);     // inputs, hovered rows
    public static final Color BORDER = new Color(0x27325C);

    // Text
    public static final Color TEXT = new Color(0xEEF1FF);
    public static final Color MUTED = new Color(0x8D98BF);
    public static final Color DIM = new Color(0x5E6998);

    // Accents
    public static final Color PURPLE = new Color(0x8B5CF6);    // electric purple
    public static final Color BLUE = new Color(0x3B82F6);      // vibrant blue
    public static final Color CYAN = new Color(0x22D3EE);
    public static final Color GOLD = new Color(0xF5C542);      // statistics highlight
    public static final Color GREEN = new Color(0x22C55E);
    public static final Color RED = new Color(0xEF4444);
    public static final Color AMBER = new Color(0xF59E0B);

    public static final String FAMILY = pickFamily();

    private static String pickFamily() {
        Set<String> have = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Roboto", "Arial"}) {
            if (have.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) {
        return new Font(FAMILY, style, 12).deriveFont(style, size);
    }

    public static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return g2;
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Color mix(Color a, Color b, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** A stable pleasant colour for a text (used for avatars and genre chips). */
    public static Color colorFor(String key) {
        Color[] palette = {PURPLE, BLUE, CYAN, GREEN, AMBER, new Color(0xEC4899), new Color(0xF97316), new Color(0x14B8A6)};
        int h = key == null ? 0 : Math.abs(key.toLowerCase().hashCode());
        return palette[h % palette.length];
    }
}
