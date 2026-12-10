package skyraid.effects;

import skyraid.core.Config;
import skyraid.ui.Draw;

import skyraid.awt.Color;
import skyraid.awt.GradientPaint;
import skyraid.awt.Graphics2D;
import skyraid.awt.RadialGradientPaint;
import skyraid.awt.geom.Ellipse2D;
import skyraid.awt.geom.Point2D;
import skyraid.awt.geom.Rectangle2D;
import java.util.Random;

/** Scrolling space background with 3 parallax layers of stars and soft nebulas. */
public class Starfield {

    private final double[] xs;
    private final double[] ys;
    private final double[] speeds;
    private final int[] layers;
    private final Random rng = new Random();
    private double scroll;

    public Starfield(int count) {
        xs = new double[count];
        ys = new double[count];
        speeds = new double[count];
        layers = new int[count];
        for (int i = 0; i < count; i++) reset(i, true);
    }

    private void reset(int i, boolean anywhere) {
        xs[i] = rng.nextDouble() * Config.WIDTH;
        ys[i] = anywhere ? rng.nextDouble() * Config.HEIGHT : -6;
        layers[i] = rng.nextInt(3);
        speeds[i] = 35 + layers[i] * 95 + rng.nextDouble() * 30;
    }

    public void update(double dt, double speedMultiplier) {
        scroll += dt * 20 * speedMultiplier;
        for (int i = 0; i < xs.length; i++) {
            ys[i] += speeds[i] * speedMultiplier * dt;
            if (ys[i] > Config.HEIGHT + 6) reset(i, false);
        }
    }

    public void render(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(5, 3, 18), 0, Config.HEIGHT, new Color(24, 10, 52)));
        g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);

        double span = Config.HEIGHT + 500;
        nebula(g, 140, (scroll * 0.6) % span - 250, 260, new Color(140, 50, 220));
        nebula(g, 470, (scroll * 0.6 + 520) % span - 250, 230, new Color(30, 130, 230));
        nebula(g, 300, (scroll * 0.4 + 300) % span - 250, 180, new Color(230, 60, 140));

        for (int i = 0; i < xs.length; i++) {
            int layer = layers[i];
            int a = 90 + layer * 80;
            g.setColor(new Color(210, 225, 255, a));
            double size = 1 + layer * 0.8;
            double length = layer == 2 ? size * 3.5 : size;
            g.fill(new Rectangle2D.Double(xs[i], ys[i], size, length));
        }
    }

    private void nebula(Graphics2D g, double cx, double cy, double r, Color c) {
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) r,
                new float[]{0f, 1f}, new Color[]{Draw.alpha(c, 0.16), Draw.alpha(c, 0)}));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
    }
}
