package skyraid.effects;

import skyraid.entities.Entity;
import skyraid.ui.Draw;
import skyraid.world.World;

import skyraid.awt.BasicStroke;
import skyraid.awt.Color;
import skyraid.awt.Graphics2D;
import skyraid.awt.geom.Ellipse2D;

/** An expanding ring of light (explosions, bombs). */
public class Shockwave extends Entity {

    private static final double DURATION = 0.45;
    private final double maxRadius;
    private final Color color;
    private double time;

    public Shockwave(double x, double y, double maxRadius, Color color) {
        super(x, y, 0, 0);
        this.maxRadius = maxRadius;
        this.color = color;
    }

    @Override
    public void update(double dt, World world) {
        time += dt;
        if (time >= DURATION) destroy();
    }

    @Override
    public void render(Graphics2D g) {
        double p = time / DURATION;
        double r = maxRadius * (1 - Math.pow(1 - p, 3));
        g.setStroke(new BasicStroke((float) (1 + 5 * (1 - p))));
        g.setColor(Draw.alpha(color, 1 - p));
        g.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
    }
}
