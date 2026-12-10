package skyraid.entities.enemies;

import skyraid.core.Config;
import skyraid.ui.Draw;
import skyraid.world.World;

import skyraid.awt.Color;
import skyraid.awt.GradientPaint;
import skyraid.awt.Graphics2D;
import skyraid.awt.Shape;
import skyraid.awt.geom.Ellipse2D;
import skyraid.awt.geom.Path2D;

/** Big, slow, armored. Fires rings of bullets. Often drops power-ups. */
public class Bomber extends Enemy {

    private static final Color COLOR = new Color(170, 90, 255);
    private static final Shape SHAPE = createShape();

    public Bomber(double x, double y, int health) {
        super(x, y, 70, 50, health, 600);
        this.vy = 45;
        this.fireTimer = 1.4;
    }

    private static Shape createShape() {
        Path2D p = new Path2D.Double();
        p.moveTo(0, 25);
        p.lineTo(18, 12);
        p.lineTo(35, 10);
        p.lineTo(35, -2);
        p.lineTo(14, -10);
        p.lineTo(8, -25);
        p.lineTo(-8, -25);
        p.lineTo(-14, -10);
        p.lineTo(-35, -2);
        p.lineTo(-35, 10);
        p.lineTo(-18, 12);
        p.closePath();
        return p;
    }

    @Override
    protected void behave(double dt, World world) {
        y += vy * dt;
        x += Math.sin(age * 0.8) * 30 * dt;
    }

    @Override
    protected boolean canFire() {
        return y > 20 && y < Config.HEIGHT * 0.6;
    }

    @Override
    protected void attack(World world) {
        shootRing(world, 10, 160, 12, age * 25, COLOR);
        shootAtPlayer(world, 260, 12, 0);
    }

    @Override
    protected double nextFireDelay() {
        return 2.3;
    }

    @Override
    public double getDropChance() {
        return 0.75;
    }

    @Override
    public boolean isBigExplosion() {
        return true;
    }

    @Override
    protected void draw(Graphics2D g) {
        g.setPaint(new GradientPaint(0, -25, new Color(60, 20, 110), 0, 25, COLOR));
        g.fill(SHAPE);
        g.setColor(new Color(220, 190, 255));
        g.draw(SHAPE);
        double pulse = 0.5 + 0.5 * Math.sin(age * 8);
        g.setColor(Draw.alpha(new Color(255, 120, 255), 0.5 + 0.4 * pulse));
        g.fill(new Ellipse2D.Double(-28, -6, 10, 10));
        g.fill(new Ellipse2D.Double(18, -6, 10, 10));
        g.setColor(new Color(255, 220, 255));
        g.fill(new Ellipse2D.Double(-5, -4, 10, 14));
        flashOverlay(g, SHAPE);
    }

    @Override
    public Color getThemeColor() {
        return COLOR;
    }
}
