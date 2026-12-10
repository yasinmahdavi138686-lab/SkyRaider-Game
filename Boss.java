package skyraid.entities.enemies;

import skyraid.core.Config;
import skyraid.effects.Particle;
import skyraid.entities.Bullet;
import skyraid.ui.Draw;
import skyraid.util.MathUtil;
import skyraid.world.World;

import skyraid.awt.BasicStroke;
import skyraid.awt.Color;
import skyraid.awt.GradientPaint;
import skyraid.awt.Graphics2D;
import skyraid.awt.Shape;
import skyraid.awt.geom.AffineTransform;
import skyraid.awt.geom.Ellipse2D;
import skyraid.awt.geom.Path2D;
import skyraid.awt.geom.Rectangle2D;
import skyraid.awt.geom.RoundRectangle2D;

/**
 * The mothership at the end of every level.
 * Has 3 PHASES (based on remaining health) and 3 attack PATTERNS.
 * The lower its health, the faster and angrier it gets.
 */
public class Boss extends Enemy {

    private static final Shape HULL = createHull();
    private static final Color FAN_COLOR = new Color(255, 90, 90);
    private static final Color SPIRAL_COLOR = new Color(255, 200, 70);
    private static final Color RING_COLOR = new Color(255, 100, 220);

    private final int level;
    private boolean entered;
    private double attackTimer = 1.5;
    private double patternTime;
    private double spiralAngle;
    private double minionTimer = 3;
    private double moveDirection = 1;
    private int pattern;

    public Boss(double x, double y, int health, int level) {
        super(x, y, 150, 100, health, 5000 * level);
        this.level = level;
    }

    private static Shape createHull() {
        Path2D p = new Path2D.Double();
        p.moveTo(0, 55);
        p.lineTo(30, 30);
        p.lineTo(75, 10);
        p.lineTo(70, -25);
        p.lineTo(35, -45);
        p.lineTo(-35, -45);
        p.lineTo(-70, -25);
        p.lineTo(-75, 10);
        p.lineTo(-30, 30);
        p.closePath();
        return p;
    }

    public int getPhase() {
        double r = getHealthRatio();
        return r > 0.66 ? 1 : r > 0.33 ? 2 : 3;
    }

    public boolean hasEntered() {
        return entered;
    }

    @Override
    protected boolean canFire() {
        return false; // the boss has its own, more complex attack system below
    }

    @Override
    protected void behave(double dt, World world) {
        if (!entered) {
            y += 70 * dt;
            if (y >= 160) entered = true;
            return;
        }
        int phase = getPhase();
        double speed = 50 + phase * 30;
        x += moveDirection * speed * dt;
        if (x < 110) {
            x = 110;
            moveDirection = 1;
        } else if (x > Config.WIDTH - 110) {
            x = Config.WIDTH - 110;
            moveDirection = -1;
        }
        y = 160 + Math.sin(age * 0.9) * 20;

        patternTime += dt;
        if (patternTime > 4.5) {
            patternTime = 0;
            pattern = (pattern + 1) % (phase == 1 ? 2 : 3);
        }

        double rate = phase == 3 ? 0.65 : phase == 2 ? 0.8 : 1.0;
        attackTimer -= dt;
        if (attackTimer <= 0) {
            switch (pattern) {
                case 0 -> {
                    for (int i = -2; i <= 2; i++) shootAtPlayer(world, 250, 12, i * 12);
                    attackTimer = 0.9 * rate;
                }
                case 1 -> {
                    for (int k = 0; k < 3; k++) {
                        double a = spiralAngle + k * 2 * Math.PI / 3;
                        world.addEnemyBullet(Bullet.fromEnemy(x, y + 25,
                                Math.cos(a) * 190, Math.sin(a) * 190, 10, SPIRAL_COLOR));
                    }
                    spiralAngle += 0.32;
                    attackTimer = 0.12 * rate;
                }
                default -> {
                    shootRing(world, 16, 170, 12, age * 30, RING_COLOR);
                    attackTimer = 1.1 * rate;
                }
            }
        }

        if (phase == 3) {
            minionTimer -= dt;
            if (minionTimer <= 0) {
                minionTimer = 5;
                world.spawnEnemy(EnemyFactory.create(EnemyType.KAMIKAZE, x - 60, y + 40, level));
                world.spawnEnemy(EnemyFactory.create(EnemyType.KAMIKAZE, x + 60, y + 40, level));
            }
        }
        if (phase >= 2 && MathUtil.chance(0.3)) { // damaged -> smoking
            world.addEffect(new Particle(x + MathUtil.rand(-60, 60), y + MathUtil.rand(-30, 20),
                    0, -40, 0.8, MathUtil.rand(4, 9), new Color(120, 110, 110)));
        }
    }

    @Override
    public boolean isBigExplosion() {
        return true;
    }

    @Override
    public double getDropChance() {
        return 0; // handled specially by the World
    }

    @Override
    protected void draw(Graphics2D g) {
        g.setColor(new Color(50, 15, 30));
        g.fill(new RoundRectangle2D.Double(-62, -5, 14, 36, 6, 6));
        g.fill(new RoundRectangle2D.Double(48, -5, 14, 36, 6, 6));

        g.setPaint(new GradientPaint(0, -45, new Color(70, 15, 30), 0, 55, new Color(170, 30, 60)));
        g.fill(HULL);
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(255, 90, 120));
        g.draw(HULL);
        g.setColor(Draw.alpha(new Color(255, 160, 180), 0.35));
        g.drawLine(-30, -32, -52, 4);
        g.drawLine(30, -32, 52, 4);
        g.drawLine(-20, -45, -10, 20);
        g.drawLine(20, -45, 10, 20);

        int phase = getPhase();
        Color core = phase == 1 ? new Color(255, 210, 80) : phase == 2 ? new Color(255, 130, 40) : new Color(255, 50, 50);
        double pulse = 0.5 + 0.5 * Math.sin(age * (4 + phase * 3));
        g.setColor(Draw.alpha(core, 0.25 + 0.25 * pulse));
        g.fill(new Ellipse2D.Double(-26, -16, 52, 52));
        g.setColor(core);
        g.fill(new Ellipse2D.Double(-12, -2, 24, 24));
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(-5, 5, 10, 10));

        AffineTransform t = g.getTransform();
        g.translate(0, 10);
        g.rotate(age * (1.5 + phase));
        g.setColor(Draw.alpha(core, 0.9));
        for (int i = 0; i < 4; i++) {
            g.fill(new Rectangle2D.Double(-3, -24, 6, 8));
            g.rotate(Math.PI / 2);
        }
        g.setTransform(t);

        flashOverlay(g, HULL);
    }

    @Override
    public Color getThemeColor() {
        return new Color(255, 90, 120);
    }
}
