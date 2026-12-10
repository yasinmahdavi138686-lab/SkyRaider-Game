package skyraid.entities;

import skyraid.core.Config;
import skyraid.core.Input;
import skyraid.ui.Draw;
import skyraid.util.MathUtil;
import skyraid.weapons.Blaster;
import skyraid.weapons.Weapon;
import skyraid.world.World;

import skyraid.awt.BasicStroke;
import skyraid.awt.Color;
import skyraid.awt.GradientPaint;
import skyraid.awt.Graphics2D;
import skyraid.awt.Shape;
import skyraid.awt.event.KeyEvent;
import skyraid.awt.geom.AffineTransform;
import skyraid.awt.geom.Ellipse2D;
import skyraid.awt.geom.Path2D;
import skyraid.awt.geom.Rectangle2D;

/**
 * The player's jet.
 * COMPOSITION + STRATEGY: the player HAS-A Weapon. Swapping the weapon object
 * changes how the player shoots without changing a single line of this class.
 */
public class Player extends Ship {

    public static final int MAX_LIVES = 5;
    public static final int MAX_BOMBS = 5;
    private static final double SPEED = 340;
    private static final double MAX_FUEL = 100;
    private static final double FUEL_DRAIN_PER_SEC = 3.0;
    private static final Shape BODY = createBody();

    private final Input input;
    private Weapon weapon = new Blaster();
    private double fireCooldown;
    private double fuel = MAX_FUEL;
    private double shieldTime;
    private double invulnerableTime;
    private double bank;
    private double animTime;
    private int lives = 3;
    private int bombs = 2;

    public Player(double x, double y, Input input) {
        super(x, y, 34, 40, 100);
        this.input = input;
    }

    private static Shape createBody() {
        Path2D p = new Path2D.Double();
        p.moveTo(0, -20);
        p.lineTo(6, -6);
        p.lineTo(17, 7);
        p.lineTo(17, 13);
        p.lineTo(6, 10);
        p.lineTo(4, 16);
        p.lineTo(-4, 16);
        p.lineTo(-6, 10);
        p.lineTo(-17, 13);
        p.lineTo(-17, 7);
        p.lineTo(-6, -6);
        p.closePath();
        return p;
    }

    @Override
    public void update(double dt, World world) {
        animTime += dt;
        tickFlash(dt);
        if (shieldTime > 0) shieldTime -= dt;
        if (invulnerableTime > 0) invulnerableTime -= dt;
        if (input == null) return;

        handleMovement(dt);
        handleShooting(dt, world);
        if (input.wasPressed(KeyEvent.VK_B, KeyEvent.VK_K) && bombs > 0) {
            bombs--;
            world.detonateBomb();
        }

        fuel -= FUEL_DRAIN_PER_SEC * dt;
        if (fuel <= 0) {
            fuel = 0;
            world.onPlayerOutOfFuel();
        }
    }

    private void handleMovement(double dt) {
        double dx = 0;
        double dy = 0;
        if (input.isDown(KeyEvent.VK_LEFT, KeyEvent.VK_A)) dx -= 1;
        if (input.isDown(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) dx += 1;
        if (input.isDown(KeyEvent.VK_UP, KeyEvent.VK_W)) dy -= 1;
        if (input.isDown(KeyEvent.VK_DOWN, KeyEvent.VK_S)) dy += 1;
        if (dx != 0 && dy != 0) { // same speed in diagonals
            dx *= Math.sqrt(0.5);
            dy *= Math.sqrt(0.5);
        }
        vx = dx * SPEED;
        vy = dy * SPEED;
        move(dt);
        x = MathUtil.clamp(x, width / 2, Config.WIDTH - width / 2);
        y = MathUtil.clamp(y, 110, Config.HEIGHT - 90);
        bank = MathUtil.lerp(bank, dx, Math.min(1, dt * 10));
    }

    private void handleShooting(double dt, World world) {
        fireCooldown -= dt;
        if (input.isDown(KeyEvent.VK_SPACE, KeyEvent.VK_J) && fireCooldown <= 0) {
            weapon.fire(this, world);          // POLYMORPHISM: we don't know which weapon it is
            fireCooldown = weapon.getCooldown();
            world.notifyPlayerFired();
        }
    }

    /** OVERRIDING: the player ignores damage while shielded or blinking. */
    @Override
    public void takeDamage(int amount) {
        if (!canBeHit()) return;
        super.takeDamage(amount);
        invulnerableTime = 0.7;
    }

    /** A smaller hitbox than the drawing = fairer, more fun dodging. */
    @Override
    public Rectangle2D getHitbox() {
        return new Rectangle2D.Double(x - width * 0.3, y - height * 0.3, width * 0.6, height * 0.6);
    }

    public void loseLife() {
        lives--;
        restoreFullHealth();
        fuel = MAX_FUEL;
        invulnerableTime = 2.5;
        weapon = weapon.downgrade();
        x = Config.WIDTH / 2.0;
        y = Config.HEIGHT - 140;
    }

    public void idleAnimate(double dt) {
        animTime += dt;
    }

    // ---------- used by power-ups ----------
    public void upgradeWeapon() {
        weapon = weapon.upgrade();
    }

    public void refuel(double amount) {
        fuel = Math.min(MAX_FUEL, fuel + amount);
    }

    public void activateShield(double seconds) {
        shieldTime = Math.max(shieldTime, seconds);
    }

    public void repair(int amount) {
        heal(amount);
    }

    public void addBomb() {
        bombs = Math.min(MAX_BOMBS, bombs + 1);
    }

    public void addLife() {
        lives = Math.min(MAX_LIVES, lives + 1);
    }

    // ---------- getters ----------
    public boolean canBeHit() {
        return shieldTime <= 0 && invulnerableTime <= 0;
    }

    public boolean hasShield() {
        return shieldTime > 0;
    }

    public Weapon getWeapon() {
        return weapon;
    }

    public double getFuelRatio() {
        return fuel / MAX_FUEL;
    }

    public int getLives() {
        return lives;
    }

    public int getBombs() {
        return bombs;
    }

    // ---------- drawing ----------
    @Override
    public void render(Graphics2D g) {
        boolean blinking = invulnerableTime > 0 && shieldTime <= 0;
        if (blinking && ((int) (animTime * 16)) % 2 == 0) return;

        AffineTransform old = g.getTransform();
        g.translate(x, y);
        drawFlame(g);
        g.scale(1 - Math.abs(bank) * 0.25, 1); // the jet "banks" when turning

        g.setPaint(new GradientPaint(0, -20, new Color(140, 230, 255), 0, 16, new Color(25, 70, 150)));
        g.fill(BODY);
        g.setStroke(new BasicStroke(1.6f));
        g.setColor(new Color(170, 245, 255));
        g.draw(BODY);
        g.setColor(new Color(255, 80, 130));
        g.fill(new Rectangle2D.Double(-17, 7, 3, 6));
        g.fill(new Rectangle2D.Double(14, 7, 3, 6));
        g.setPaint(new GradientPaint(0, -12, Color.WHITE, 0, 0, new Color(60, 180, 255)));
        g.fill(new Ellipse2D.Double(-3.5, -12, 7, 11));
        if (isFlashing()) {
            g.setColor(Draw.alpha(Color.WHITE, 0.85));
            g.fill(BODY);
        }
        g.setTransform(old);

        if (shieldTime > 0) drawShield(g);
    }

    private void drawFlame(Graphics2D g) {
        double len = 10 + Math.sin(animTime * 45) * 3 + (vy < 0 ? 9 : 0) - (vy > 0 ? 4 : 0);
        Path2D outer = new Path2D.Double();
        outer.moveTo(-5, 15);
        outer.lineTo(5, 15);
        outer.lineTo(0, 15 + len);
        outer.closePath();
        g.setColor(new Color(255, 120, 30, 210));
        g.fill(outer);
        Path2D inner = new Path2D.Double();
        inner.moveTo(-2.5, 15);
        inner.lineTo(2.5, 15);
        inner.lineTo(0, 15 + len * 0.6);
        inner.closePath();
        g.setColor(new Color(255, 245, 160));
        g.fill(inner);
    }

    private void drawShield(Graphics2D g) {
        if (shieldTime < 2 && ((int) (animTime * 10)) % 2 == 0) return; // blinks before ending
        double pulse = 0.5 + 0.5 * Math.sin(animTime * 8);
        double r = 30 + pulse * 2;
        Ellipse2D circle = new Ellipse2D.Double(x - r, y - r, r * 2, r * 2);
        g.setColor(Draw.alpha(new Color(80, 220, 255), 0.15 + 0.1 * pulse));
        g.fill(circle);
        g.setStroke(new BasicStroke(2f));
        g.setColor(Draw.alpha(new Color(160, 240, 255), 0.85));
        g.draw(circle);
    }
}
