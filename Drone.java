package skyraid.entities.enemies;

import skyraid.core.Config;
import skyraid.util.MathUtil;
import skyraid.world.World;

import skyraid.awt.Color;
import skyraid.awt.GradientPaint;
import skyraid.awt.Graphics2D;
import skyraid.awt.Shape;
import skyraid.awt.geom.Ellipse2D;
import skyraid.awt.geom.Path2D;

/** Small, fast fighter that weaves left and right in a sine wave. */
public class Drone extends Enemy {

    private static final Color COLOR = new Color(255, 70, 120);
    private static final Shape SHAPE = createShape();

    private final double baseX;
    private final double amplitude;
    private final double frequency;
    private final double phase;

    public Drone(double x, double y, int health, double amplitude, double phase) {
        super(x, y, 28, 26, health, 100);
        this.baseX = x;
        this.amplitude = amplitude;
        this.phase = phase;
        this.frequency = 2.2;
        this.vy = 150;
        this.fireTimer = MathUtil.rand(0.8, 2.5);
    }

    private static Shape createShape() {
        Path2D p = new Path2D.Double();
        p.moveTo(0, 14);
        p.lineTo(14, -4);
        p.lineTo(8, -12);
        p.lineTo(0, -6);
        p.lineTo(-8, -12);
        p.lineTo(-14, -4);
        p.closePath();
        return p;
    }

    @Override
    protected void behave(double dt, World world) {
        y += vy * dt;
        x = MathUtil.clamp(baseX + Math.sin(age * frequency + phase) * amplitude, 15, Config.WIDTH - 15);
    }

    @Override
    protected void attack(World world) {
        shootAtPlayer(world, 240, 10, 0);
    }

    @Override
    protected double nextFireDelay() {
        return MathUtil.rand(2.2, 3.8);
    }

    @Override
    protected void draw(Graphics2D g) {
        g.setPaint(new GradientPaint(0, -12, new Color(120, 20, 60), 0, 14, COLOR));
        g.fill(SHAPE);
        g.setColor(new Color(255, 160, 190));
        g.draw(SHAPE);
        g.setColor(new Color(255, 240, 120));
        g.fill(new Ellipse2D.Double(-3, -2, 6, 6));
        flashOverlay(g, SHAPE);
    }

    @Override
    public Color getThemeColor() {
        return COLOR;
    }
}
