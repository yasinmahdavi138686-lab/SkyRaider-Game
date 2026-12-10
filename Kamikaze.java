package skyraid.entities.enemies;

import skyraid.effects.Particle;
import skyraid.entities.Player;
import skyraid.ui.Draw;
import skyraid.util.MathUtil;
import skyraid.world.World;

import skyraid.awt.BasicStroke;
import skyraid.awt.Color;
import skyraid.awt.GradientPaint;
import skyraid.awt.Graphics2D;
import skyraid.awt.Shape;
import skyraid.awt.geom.Ellipse2D;
import skyraid.awt.geom.Path2D;

/** Locks onto the player's position, flashes a warning, then dives at full speed. */
public class Kamikaze extends Enemy {

    private static final Color COLOR = new Color(170, 255, 60);
    private static final Shape SHAPE = createShape();
    private static final double LOCK_TIME = 0.9;

    private boolean diving;
    private double speed;
    private double dirX;
    private double dirY = 1;

    public Kamikaze(double x, double y, int health) {
        super(x, y, 24, 30, health, 150);
    }

    private static Shape createShape() {
        Path2D p = new Path2D.Double();
        p.moveTo(0, 16);
        p.lineTo(11, -7);
        p.lineTo(4, -3);
        p.lineTo(0, -14);
        p.lineTo(-4, -3);
        p.lineTo(-11, -7);
        p.closePath();
        return p;
    }

    @Override
    protected void behave(double dt, World world) {
        if (!diving) {
            y += Math.max(30, (130 - y) * 2.5) * dt;
            if (age > LOCK_TIME) {
                Player p = world.getPlayer();
                double dx = p.getX() - x;
                double dy = p.getY() - y;
                double len = Math.max(1, Math.hypot(dx, dy));
                dirX = dx / len;
                dirY = dy / len;
                speed = 150;
                diving = true;
            }
        } else {
            speed = Math.min(720, speed + 950 * dt);
            x += dirX * speed * dt;
            y += dirY * speed * dt;
            if (MathUtil.chance(0.7)) {
                world.addEffect(new Particle(x - dirX * 14, y - dirY * 14,
                        MathUtil.rand(-30, 30), MathUtil.rand(-30, 30), 0.35, 4, COLOR));
            }
        }
    }

    @Override
    protected boolean canFire() {
        return false; // its body IS the weapon
    }

    @Override
    protected void draw(Graphics2D g) {
        if (!diving) {
            double pulse = 0.5 + 0.5 * Math.sin(age * 25);
            g.setStroke(new BasicStroke(2f));
            g.setColor(Draw.alpha(new Color(255, 60, 60), 0.4 + 0.5 * pulse));
            g.draw(new Ellipse2D.Double(-20, -20, 40, 40));
        } else {
            g.rotate(Math.atan2(dirY, dirX) - Math.PI / 2);
        }
        g.setPaint(new GradientPaint(0, -14, new Color(40, 90, 10), 0, 16, COLOR));
        g.fill(SHAPE);
        g.setColor(new Color(230, 255, 180));
        g.draw(SHAPE);
        flashOverlay(g, SHAPE);
    }

    @Override
    public Color getThemeColor() {
        return COLOR;
    }
}
