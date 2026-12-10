package skyraid.effects;

import skyraid.entities.Entity;
import skyraid.ui.Draw;
import skyraid.world.World;

import skyraid.awt.Color;
import skyraid.awt.Graphics2D;
import skyraid.awt.geom.Ellipse2D;

/** A tiny glowing spark used for explosions and engine trails. */
public class Particle extends Entity {

    private final double maxLife;
    private final double size;
    private final Color color;
    private double life;

    public Particle(double x, double y, double vx, double vy, double life, double size, Color color) {
        super(x, y, size, size);
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.size = size;
        this.color = color;
    }

    @Override
    public void update(double dt, World world) {
        life -= dt;
        if (life <= 0) {
            destroy();
            return;
        }
        double drag = Math.max(0, 1 - 2.5 * dt);
        vx *= drag;
        vy *= drag;
        move(dt);
    }

    @Override
    public void render(Graphics2D g) {
        double t = life / maxLife;
        double s = size * (0.4 + 0.6 * t);
        g.setColor(Draw.alpha(color, t));
        g.fill(new Ellipse2D.Double(x - s / 2, y - s / 2, s, s));
    }
}
