package skyraid.entities.enemies;

import skyraid.core.Config;
import skyraid.entities.Bullet;
import skyraid.entities.Player;
import skyraid.entities.Ship;
import skyraid.ui.Draw;
import skyraid.world.World;

import skyraid.awt.Color;
import skyraid.awt.Graphics2D;
import skyraid.awt.Shape;
import skyraid.awt.geom.AffineTransform;

/**
 * Base class of all enemies.
 * TEMPLATE METHOD pattern: update() is FINAL and defines the fixed steps of an
 * enemy's turn; subclasses only fill in the "holes" (behave, attack, draw...).
 */
public abstract class Enemy extends Ship {

    private final int scoreValue;
    protected double age;
    protected double fireTimer = 1.5;

    protected Enemy(double x, double y, double width, double height, int health, int scoreValue) {
        super(x, y, width, height, health);
        this.scoreValue = scoreValue;
    }

    @Override
    public final void update(double dt, World world) {
        age += dt;
        tickFlash(dt);
        behave(dt, world);                       // 1) move (different for every enemy)
        if (canFire()) {                         // 2) shoot (different for every enemy)
            fireTimer -= dt;
            if (fireTimer <= 0) {
                attack(world);
                fireTimer = nextFireDelay();
            }
        }
        if (age > 2 && isOffScreen(60)) destroy(); // 3) clean up (same for all)
    }

    @Override
    public final void render(Graphics2D g) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        draw(g); // each enemy draws itself around (0,0)
        g.setTransform(old);
    }

    // ----- abstract "holes" every enemy MUST fill -----
    protected abstract void behave(double dt, World world);

    protected abstract void draw(Graphics2D g);

    public abstract Color getThemeColor();

    // ----- "hooks" with a default that enemies MAY override -----
    protected void attack(World world) { }

    protected double nextFireDelay() {
        return 2.0;
    }

    protected boolean canFire() {
        return y > 30 && y < Config.HEIGHT * 0.7;
    }

    public double getDropChance() {
        return 0.07;
    }

    public boolean isBigExplosion() {
        return false;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    // ----- helpers shared by all enemies -----
    protected void flashOverlay(Graphics2D g, Shape shape) {
        if (isFlashing()) {
            g.setColor(Draw.alpha(Color.WHITE, 0.55));
            g.fill(shape);
        }
    }

    protected void shootAtPlayer(World world, double speed, int damage, double offsetDeg) {
        Player p = world.getPlayer();
        double a = Math.atan2(p.getY() - y, p.getX() - x) + Math.toRadians(offsetDeg);
        world.addEnemyBullet(Bullet.fromEnemy(x, y + height * 0.4,
                Math.cos(a) * speed, Math.sin(a) * speed, damage, getThemeColor()));
    }

    protected void shootRing(World world, int count, double speed, int damage, double rotationDeg, Color color) {
        double rot = Math.toRadians(rotationDeg);
        for (int i = 0; i < count; i++) {
            double a = rot + i * 2 * Math.PI / count;
            world.addEnemyBullet(Bullet.fromEnemy(x, y, Math.cos(a) * speed, Math.sin(a) * speed, damage, color));
        }
    }
}
