package skyraid.ui;

import skyraid.core.Config;
import skyraid.util.MathUtil;

import skyraid.awt.BasicStroke;
import skyraid.awt.Color;
import skyraid.awt.Font;
import skyraid.awt.FontMetrics;
import skyraid.awt.Graphics2D;
import skyraid.awt.geom.RoundRectangle2D;

/** Drawing helpers and shared fonts (static utility class). */
public final class Draw {

    public static final Font HUGE = new Font("Arial Black", Font.PLAIN, 58);
    public static final Font BIG = new Font("Arial Black", Font.PLAIN, 40);
    public static final Font MEDIUM = new Font("Arial Black", Font.PLAIN, 22);
    public static final Font MONO_BIG = new Font("Consolas", Font.BOLD, 24);
    public static final Font SMALL = new Font("Consolas", Font.BOLD, 16);
    public static final Font TINY = new Font("Consolas", Font.BOLD, 12);

    private Draw() { }

    /** Same color with a new transparency (0 = invisible, 1 = solid). */
    public static Color alpha(Color c, double alpha) {
        int a = (int) Math.round(MathUtil.clamp(alpha, 0, 1) * 255);
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    public static void text(Graphics2D g, String s, Font f, double x, double y, Color c) {
        g.setFont(f);
        g.setColor(c);
        g.drawString(s, (float) x, (float) y);
    }

    public static void textRight(Graphics2D g, String s, Font f, double rightX, double y, Color c) {
        g.setFont(f);
        text(g, s, f, rightX - g.getFontMetrics().stringWidth(s), y, c);
    }

    public static void textCenteredAt(Graphics2D g, String s, Font f, double cx, double y, Color c) {
        g.setFont(f);
        text(g, s, f, cx - g.getFontMetrics().stringWidth(s) / 2.0, y, c);
    }

    public static void centered(Graphics2D g, String s, Font f, double y, Color c) {
        textCenteredAt(g, s, f, Config.WIDTH / 2.0, y, c);
    }

    /** Neon-style text with a soft glow around it. */
    public static void glowCentered(Graphics2D g, String s, Font f, double y, Color c) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        float x = (float) ((Config.WIDTH - fm.stringWidth(s)) / 2.0);
        float yy = (float) y;
        for (int r = 5; r >= 1; r--) {
            g.setColor(alpha(c, 0.07 + 0.03 * (5 - r)));
            g.drawString(s, x - r, yy);
            g.drawString(s, x + r, yy);
            g.drawString(s, x, yy - r);
            g.drawString(s, x, yy + r);
        }
        g.setColor(c);
        g.drawString(s, x, yy);
    }

    /** A labelled progress bar (health, fuel, boss...). */
    public static void bar(Graphics2D g, double x, double y, double w, double h,
                           double ratio, Color fill, String label) {
        ratio = MathUtil.clamp(ratio, 0, 1);
        if (label != null) text(g, label, TINY, x, y - 4, new Color(170, 185, 220));
        g.setColor(new Color(255, 255, 255, 30));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
        if (ratio > 0) {
            g.setColor(alpha(fill, 0.35));
            g.fill(new RoundRectangle2D.Double(x - 2, y - 2, w * ratio + 4, h + 4, h + 4, h + 4));
            g.setColor(fill);
            g.fill(new RoundRectangle2D.Double(x, y, w * ratio, h, h, h));
        }
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(255, 255, 255, 70));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, h, h));
    }
}
