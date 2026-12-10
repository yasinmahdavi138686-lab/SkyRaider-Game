package skyraid.entities;

/**
 * INHERITANCE level 2: Entity -> Ship.
 * Common things for every ship (player and enemies): health + hit flash.
 * Still abstract, because a "general ship" doesn't exist in the game.
 */
public abstract class Ship extends Entity implements Damageable {

    private final int maxHealth;
    private int health;
    private double hitFlash;

    protected Ship(double x, double y, double width, double height, int maxHealth) {
        super(x, y, width, height);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    @Override
    public void takeDamage(int amount) {
        if (amount <= 0 || isDestroyed()) return;
        health = Math.max(0, health - amount);
        hitFlash = 0.07;
    }

    protected void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    protected void restoreFullHealth() {
        health = maxHealth;
    }

    protected void tickFlash(double dt) {
        if (hitFlash > 0) hitFlash -= dt;
    }

    protected boolean isFlashing() {
        return hitFlash > 0;
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    public double getHealthRatio() {
        return (double) health / maxHealth;
    }
}
