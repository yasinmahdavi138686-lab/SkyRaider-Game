package skyraid.entities;

import skyraid.effects.Particle;
import skyraid.entities.enemies.Enemy;
import skyraid.util.MathUtil;
import skyraid.world.World;

import skyraid.awt.Color;
import skyraid.awt.Graphics2D;
import skyraid.awt.geom.AffineTransform;
import skyraid.awt.geom.Path2D;

/**
 * INHERITANCE + OVERRIDING: a Bullet that steers itself toward the nearest enemy.
 * The rest of the game treats it as a normal Bullet (POLYMORPHISM).
 */
public class HomingMissile extends Bullet {

    private static final double SPEED = 470;
    private static final double TURN_RATE = 6.0; // radians per second
    private double age;

    public HomingMissile(double x, double y, double angleDeg) {
        super(x, y,
                Math.sin(Math.toRadians(angleDeg)) * SPEED,
                -Math.cos(Math.toRadians(angleDeg)) * SPEED,
                16, true, new Color(255, 170, 60));
    }

    @Override
    public void update(double dt, World world) {
        age += dt;
        Enemy target = age > 0.12 ? world.findNearestEnemy(x, y) : null;
        if (target != null) {
            double desired = Math.atan2(target.getY() - y, target.getX() - x);
            double current = Math.atan2(vy, vx);
            double diff = MathUtil.wrapAngle(desired - current);
            current += MathUtil.clamp(diff, -TURN_RATE * dt, TURN_RATE * dt);
            vx = Math.cos(current) * SPEED;
            vy = Math.sin(current) * SPEED;
        }
        move(dt);
        if (MathUtil.chance(0.6)) {
            world.addEffect(new Particle(x - vx * 0.02, y - vy * 0.02,
                    MathUtil.rand(-20, 20), MathUtil.rand(-20, 20), 0.3, 3, new Color(255, 200, 120)));
        }
        if (isOffScreen(40) || age > 4) destroy();
    }

    @Override
    public void render(Graphics2D g) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.rotate(Math.atan2(vx, -vy));
        Path2D body = new Path2D.Double();
        body.moveTo(0, -8);
        body.lineTo(3, -3);
        body.lineTo(3, 6);
        body.lineTo(-3, 6);
        body.lineTo(-3, -3);
        body.closePath();
        g.setColor(new Color(230, 230, 240));
        g.fill(body);
        g.setColor(getColor());
        g.fillRect(-3, 3, 6, 3);
        g.setTransform(old);
    }
}
