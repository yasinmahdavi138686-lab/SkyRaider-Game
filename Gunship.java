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
import skyraid.awt.geom.Rectangle2D;

/** Flies in, parks, strafes sideways and fires 3-shot bursts. Then leaves. */
public class Gunship extends Enemy {

    private static final Color COLOR = new Color(255, 150, 40);
    private static final Shape SHAPE = createShape();
    private static final double STAY_TIME = 9;

    private final double targetY;
    private double direction;

    public Gunship(double x, double y, int health) {
        super(x, y, 40, 34, health, 250);
        this.targetY = MathUtil.rand(130, 280);
        this.direction = MathUtil.chance(0.5) ? 1 : -1;
        this.fireTimer = 1.2;
    }

    private static Shape createShape() {
        Path2D p = new Path2D.Double();
        p.moveTo(0, 18);
        p.lineTo(20, 4);
        p.lineTo(20, -10);
        p.lineTo(10, -17);
        p.lineTo(-10, -17);
        p.lineTo(-20, -10);
        p.lineTo(-20, 4);
        p.closePath();
        return p;
    }

    @Override
    protected void behave(double dt, World world) {
        if (age > STAY_TIME) {
            y += 230 * dt;                                   // leave the screen
        } else if (y < targetY) {
            y += Math.max(70, (targetY - y) * 3) * dt;       // fly in, slowing down
        } else {
            x += direction * 90 * dt;                        // strafe
            if (x < 40 || x > Config.WIDTH - 40) direction = -direction;
            x = MathUtil.clamp(x, 40, Config.WIDTH - 40);
        }
    }

    @Override
    protected boolean canFire() {
        return age < STAY_TIME && super.canFire();
    }

    @Override
    protected void attack(World world) {
        for (int i = -1; i <= 1; i++) shootAtPlayer(world, 230, 12, i * 12);
    }

    @Override
    protected double nextFireDelay() {
        return MathUtil.rand(1.6, 2.4);
    }

    @Override
    public double getDropChance() {
        return 0.18;
    }

    @Override
    protected void draw(Graphics2D g) {
        g.setColor(new Color(90, 50, 20));
        g.fill(new Rectangle2D.Double(-15, 6, 5, 12));
        g.fill(new Rectangle2D.Double(10, 6, 5, 12));
        g.setPaint(new GradientPaint(0, -17, new Color(110, 50, 10), 0, 18, COLOR));
        g.fill(SHAPE);
        g.setColor(new Color(255, 210, 150));
        g.draw(SHAPE);
        g.setColor(new Color(120, 240, 255));
        g.fill(new Ellipse2D.Double(-5, -6, 10, 12));
        flashOverlay(g, SHAPE);
    }

    @Override
    public Color getThemeColor() {
        return COLOR;
    }
}
