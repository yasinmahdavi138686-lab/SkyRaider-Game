package skyraid.entities;

import skyraid.ui.Draw;
import skyraid.world.World;

import skyraid.awt.Color;
import skyraid.awt.Graphics2D;
import skyraid.awt.geom.AffineTransform;
import skyraid.awt.geom.Ellipse2D;
import skyraid.awt.geom.RoundRectangle2D;

/** A projectile. "friendly" bullets hurt enemies, the others hurt the player. */
public class Bullet extends Entity {

    private final int damage;
    private final boolean friendly;
    private final Color color;

    protected Bullet(double x, double y, double vx, double vy, int damage, boolean friendly, Color color) {
        super(x, y, friendly ? 5 : 9, friendly ? 14 : 9);
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.friendly = friendly;
        this.color = color;
    }

    /** STATIC FACTORY METHOD: a player bullet. angle 0 = straight up. */
    public static Bullet fromPlayer(double x, double y, double angleDeg, double speed, int damage, Color color) {
        double a = Math.toRadians(angleDeg);
        return new Bullet(x, y, Math.sin(a) * speed, -Math.cos(a) * speed, damage, true, color);
    }

    /** STATIC FACTORY METHOD: an enemy bullet with a given velocity. */
    public static Bullet fromEnemy(double x, double y, double vx, double vy, int damage, Color color) {
        return new Bullet(x, y, vx, vy, damage, false, color);
    }

    @Override
    public void update(double dt, World world) {
        move(dt);
        if (isOffScreen(20)) destroy();
    }

    @Override
    public void render(Graphics2D g) {
        if (friendly) {
            AffineTransform old = g.getTransform();
            g.translate(x, y);
            g.rotate(Math.atan2(vx, -vy));
            g.setColor(Draw.alpha(color, 0.3));
            g.fill(new RoundRectangle2D.Double(-4.5, -11, 9, 22, 9, 9));
            g.setColor(color);
            g.fill(new RoundRectangle2D.Double(-2, -7, 4, 14, 4, 4));
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Double(-1, -5, 2, 8, 2, 2));
            g.setTransform(old);
        } else {
            g.setColor(Draw.alpha(color, 0.3));
            g.fill(new Ellipse2D.Double(x - 8, y - 8, 16, 16));
            g.setColor(color);
            g.fill(new Ellipse2D.Double(x - 5, y - 5, 10, 10));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(x - 2, y - 2, 4, 4));
        }
    }

    public int getDamage() {
        return damage;
    }

    public boolean isFriendly() {
        return friendly;
    }

    public Color getColor() {
        return color;
    }
}
