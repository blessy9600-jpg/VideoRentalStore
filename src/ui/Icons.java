package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/** Vector icons drawn with Java2D, so they look sharp at any size and need no image files. */
public final class Icons {

    private Icons() {
    }

    public enum Ic {
        HOME, FILM, USERS, TICKET, COIN, CHART, GEAR, EXIT, PLUS, SEARCH, EDIT, TRASH, REFRESH,
        CHECK, RETURN, CLOCK, CALENDAR, ALERT, STORE, DOWNLOAD, X, PLAY, USER
    }

    public static Icon icon(final Ic ic, final int size, final Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                paint((Graphics2D) g, ic, x, y, size, color);
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    private static void poly(Graphics2D g, boolean close, double... p) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) {
            path.lineTo(p[i], p[i + 1]);
        }
        if (close) {
            path.closePath();
        }
        g.draw(path);
    }

    private static void line(Graphics2D g, double x1, double y1, double x2, double y2) {
        poly(g, false, x1, y1, x2, y2);
    }

    /** Paints the icon inside a size x size box whose top-left corner is (x, y). Designed on a 24 x 24 grid. */
    public static void paint(Graphics2D g0, Ic ic, double x, double y, double size, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.aa(g);
        g.translate(x, y);
        double s = size / 24.0;
        g.scale(s, s);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (ic) {
            case HOME:
                poly(g, false, 3, 11, 12, 3, 21, 11);
                poly(g, false, 5, 9.5, 5, 20, 10, 20, 10, 14, 14, 14, 14, 20, 19, 20, 19, 9.5);
                break;
            case FILM:
                g.draw(new RoundRectangle2D.Double(3, 4, 18, 16, 3, 3));
                line(g, 7.5, 4, 7.5, 20);
                line(g, 16.5, 4, 16.5, 20);
                line(g, 3, 9, 7.5, 9);
                line(g, 3, 15, 7.5, 15);
                line(g, 16.5, 9, 21, 9);
                line(g, 16.5, 15, 21, 15);
                break;
            case USERS:
                g.draw(new Ellipse2D.Double(5.5, 4.5, 7, 7));
                g.draw(new Arc2D.Double(2.5, 14, 13, 13, 0, 180, Arc2D.OPEN));
                g.draw(new Ellipse2D.Double(14.5, 6.5, 5, 5));
                g.draw(new Arc2D.Double(14, 14.5, 8, 8, 10, 150, Arc2D.OPEN));
                break;
            case USER:
                g.draw(new Ellipse2D.Double(7.5, 3.5, 9, 9));
                g.draw(new Arc2D.Double(3.5, 14.5, 17, 17, 0, 180, Arc2D.OPEN));
                break;
            case TICKET:
                g.draw(new RoundRectangle2D.Double(3, 6, 18, 12, 3, 3));
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{2f, 2.6f}, 0f));
                line(g, 15, 8, 15, 16);
                break;
            case COIN: {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                line(g, 8.5, 8, 15.5, 8);
                line(g, 8.5, 11.2, 15.5, 11.2);
                Path2D.Double p = new Path2D.Double();
                p.moveTo(9.5, 8);
                p.curveTo(15, 8, 15, 14, 9.5, 14);
                p.lineTo(14.5, 17.5);
                g.draw(p);
                break;
            }
            case CHART:
                line(g, 3.5, 20.5, 20.5, 20.5);
                g.setStroke(new BasicStroke(3.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                line(g, 7, 17, 7, 12.5);
                line(g, 12, 17, 12, 6);
                line(g, 17, 17, 17, 9.5);
                break;
            case GEAR: {
                Path2D.Double p = new Path2D.Double();
                int n = 8;
                boolean first = true;
                for (int i = 0; i < n; i++) {
                    double a = i * 2 * Math.PI / n;
                    double[][] pts = {{a - 0.34, 7.2}, {a - 0.20, 9.8}, {a + 0.20, 9.8}, {a + 0.34, 7.2}};
                    for (double[] pt : pts) {
                        double px = 12 + pt[1] * Math.cos(pt[0]);
                        double py = 12 + pt[1] * Math.sin(pt[0]);
                        if (first) {
                            p.moveTo(px, py);
                            first = false;
                        } else {
                            p.lineTo(px, py);
                        }
                    }
                }
                p.closePath();
                g.draw(p);
                g.draw(new Ellipse2D.Double(9, 9, 6, 6));
                break;
            }
            case EXIT:
                poly(g, false, 10, 4, 5, 4, 5, 20, 10, 20);
                line(g, 10, 12, 21, 12);
                poly(g, false, 17, 8, 21, 12, 17, 16);
                break;
            case PLUS:
                line(g, 12, 5, 12, 19);
                line(g, 5, 12, 19, 12);
                break;
            case SEARCH:
                g.draw(new Ellipse2D.Double(4, 4, 12, 12));
                line(g, 14.5, 14.5, 20, 20);
                break;
            case EDIT:
                poly(g, true, 4, 20, 4.8, 15.6, 16, 4.4, 19.6, 8, 8.4, 19.2);
                line(g, 13.6, 6.8, 17.2, 10.4);
                break;
            case TRASH:
                line(g, 4, 7, 20, 7);
                poly(g, false, 9, 7, 9, 4, 15, 4, 15, 7);
                poly(g, false, 6, 7, 7, 20, 17, 20, 18, 7);
                line(g, 10, 11, 10, 16);
                line(g, 14, 11, 14, 16);
                break;
            case REFRESH:
                g.draw(new Arc2D.Double(5, 5, 14, 14, 40, 280, Arc2D.OPEN));
                poly(g, false, 18.5, 11.5, 17.6, 16.8, 12.6, 16.2);
                break;
            case CHECK:
                poly(g, false, 4.5, 12.5, 10, 18, 19.5, 6.5);
                break;
            case RETURN: {
                poly(g, false, 8.5, 4, 4, 8.5, 8.5, 13);
                Path2D.Double p = new Path2D.Double();
                p.moveTo(4, 8.5);
                p.lineTo(14, 8.5);
                p.curveTo(19.5, 8.5, 19.5, 19, 14, 19);
                p.lineTo(8, 19);
                g.draw(p);
                break;
            }
            case CLOCK:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                poly(g, false, 12, 7, 12, 12, 15.5, 14);
                break;
            case CALENDAR:
                g.draw(new RoundRectangle2D.Double(3.5, 5, 17, 15.5, 3, 3));
                line(g, 3.5, 10, 20.5, 10);
                line(g, 8, 3, 8, 7);
                line(g, 16, 3, 16, 7);
                break;
            case ALERT:
                poly(g, true, 12, 3.5, 21.5, 20, 2.5, 20);
                line(g, 12, 9.5, 12, 14);
                line(g, 12, 17, 12, 17.1);
                break;
            case STORE:
                poly(g, false, 4.5, 10.5, 4.5, 20, 19.5, 20, 19.5, 10.5);
                poly(g, true, 3, 10, 5.2, 4, 18.8, 4, 21, 10);
                g.draw(new RoundRectangle2D.Double(10, 14, 4, 6, 1, 1));
                break;
            case DOWNLOAD:
                line(g, 12, 4, 12, 15);
                poly(g, false, 7.5, 10.5, 12, 15, 16.5, 10.5);
                poly(g, false, 4, 16, 4, 20, 20, 20, 20, 16);
                break;
            case X:
                line(g, 6, 6, 18, 18);
                line(g, 18, 6, 6, 18);
                break;
            case PLAY: {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(8, 5);
                p.lineTo(8, 19);
                p.lineTo(19.5, 12);
                p.closePath();
                g.fill(p);
                g.draw(p);
                break;
            }
            default:
                break;
        }
        g.dispose();
    }
}
