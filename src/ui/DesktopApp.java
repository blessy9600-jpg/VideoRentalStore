package ui;

import ui.Ui.Btn;
import ui.Ui.Kind;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import javax.swing.BorderFactory;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

/** Entry point of the desktop application:  java ui.DesktopApp  */
public class DesktopApp {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            UIManager.put("ToolTip.background", Theme.CARD2);
            UIManager.put("ToolTip.foreground", Theme.TEXT);
            UIManager.put("ToolTip.border", BorderFactory.createLineBorder(Theme.BORDER));
            UIManager.put("ToolTip.font", Theme.font(java.awt.Font.PLAIN, 12f));
            new Splash().start();
        });
    }

    /** Start-up window: shows progress while connecting to MySQL, or a clear error with Retry. */
    private static final class Splash extends JFrame {
        private String message = "Connecting to MySQL...";
        private String detail = "";
        private boolean failed;
        private float angle;
        private final Timer spin = new Timer(16, e -> {
            angle += 8f;
            repaint();
        });
        private final JPanel buttons = new JPanel();

        Splash() {
            setUndecorated(true);
            setIconImage(Sidebar.logoImage(64));
            setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            JPanel root = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = Theme.aa(g0.create());
                    int w = getWidth(), h = getHeight();
                    g.setPaint(new GradientPaint(0, 0, new Color(0x151B3D), w, h, new Color(0x0A0F1F)));
                    g.fillRect(0, 0, w, h);
                    g.setPaint(new GradientPaint(0, 0, Theme.PURPLE, w, 0, Theme.BLUE));
                    g.fillRect(0, 0, w, 4);
                    g.setColor(Theme.alpha(Theme.PURPLE, 140));
                    g.drawRect(0, 0, w - 1, h - 1);
                    g.drawImage(Sidebar.logoImage(76), (w - 76) / 2, 34, null);
                    g.setFont(Theme.font(java.awt.Font.BOLD, 24f));
                    g.setColor(Theme.TEXT);
                    FontMetrics fm = g.getFontMetrics();
                    String t = "VIDEO RENTAL STORE";
                    g.drawString(t, (w - fm.stringWidth(t)) / 2, 148);
                    g.setFont(Theme.font(java.awt.Font.PLAIN, 13f));
                    g.setColor(Theme.GOLD);
                    fm = g.getFontMetrics();
                    String s = "Management System  •  Java  •  JDBC  •  MySQL";
                    g.drawString(s, (w - fm.stringWidth(s)) / 2, 170);
                    if (!failed) {
                        g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g.setColor(Theme.alpha(Color.WHITE, 24));
                        g.draw(new Arc2D.Double(w / 2.0 - 13, 200, 26, 26, 0, 360, Arc2D.OPEN));
                        g.setPaint(new GradientPaint(w / 2f - 13, 200, Theme.PURPLE, w / 2f + 13, 226, Theme.CYAN));
                        g.draw(new Arc2D.Double(w / 2.0 - 13, 200, 26, 26, -angle, 100, Arc2D.OPEN));
                    }
                    g.setFont(Theme.font(failed ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 13.5f));
                    g.setColor(failed ? Theme.RED : Theme.MUTED);
                    fm = g.getFontMetrics();
                    int y = failed ? 206 : 252;
                    g.drawString(message, (w - fm.stringWidth(message)) / 2, y);
                    if (failed) {
                        g.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
                        g.setColor(Theme.MUTED);
                        fm = g.getFontMetrics();
                        int ly = y + 22;
                        for (String line : detail.split("\n")) {
                            g.drawString(line, (w - fm.stringWidth(line)) / 2, ly);
                            ly += 18;
                        }
                    }
                    g.dispose();
                }
            };
            root.setPreferredSize(new Dimension(560, 360));
            buttons.setOpaque(false);
            buttons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 0));
            buttons.setBorder(BorderFactory.createEmptyBorder(0, 0, 26, 0));
            Btn retry = new Btn("Retry", Icons.Ic.REFRESH, Kind.PRIMARY);
            retry.addActionListener(e -> start());
            Btn quit = new Btn("Exit", null, Kind.SECONDARY);
            quit.addActionListener(e -> System.exit(1));
            buttons.add(retry);
            buttons.add(quit);
            buttons.setVisible(false);
            root.add(buttons, BorderLayout.SOUTH);
            setContentPane(root);
            pack();
            setLocationRelativeTo(null);
        }

        void start() {
            failed = false;
            message = "Connecting to MySQL...";
            buttons.setVisible(false);
            setVisible(true);
            spin.start();
            final long t0 = System.currentTimeMillis();
            new SwingWorker<Void, String>() {
                @Override
                protected Void doInBackground() throws Exception {
                    App.load();
                    long wait = 900 - (System.currentTimeMillis() - t0);
                    if (wait > 0) {
                        Thread.sleep(wait);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        spin.stop();
                        message = "Opening dashboard...";
                        App.frame = new MainFrame();
                        App.frame.setVisible(true);
                        dispose();
                    } catch (Exception ex) {
                        Throwable c = ex.getCause() != null ? ex.getCause() : ex;
                        failed = true;
                        spin.stop();
                        message = "Could not start the application";
                        String m = String.valueOf(c.getMessage());
                        if (m.length() > 78) {
                            m = m.substring(0, 75) + "...";
                        }
                        detail = m + "\n\nCheck that MySQL is running, db.properties has the right user/password,\n"
                                + "sql/schema.sql was executed, and the MySQL Connector/J .jar is inside the lib folder.";
                        buttons.setVisible(true);
                        c.printStackTrace();
                        repaint();
                    }
                }
            }.execute();
        }
    }
}
