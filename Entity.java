package skyraid.entities;

import skyraid.core.Config;
import skyraid.world.World;

import skyraid.awt.Graphics2D;
import skyraid.awt.geom.Rectangle2D;

/**
 * ABSTRACTION: the base of EVERYTHING that lives in the game world
 * (player, enemies, bullets, power-ups, particles...).
 * It says WHAT every object can do (update, render), and each subclass decides HOW.
 */
public abstract class Entity {

    // ENCAPSULATION: protected = visible to subclasses only, not to the whole world
    protected double x;
    protected double y;          // (x, y) is the CENTER of the object
    protected double width;
    protected double height;
    protected double vx;
    protected double vy;         // velocity in pixels per second
    private boolean alive = true; // private: only changed through destroy()

    protected Entity(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** Game logic for one frame. dt = seconds since the last frame. */
    public abstract void update(double dt, World world);

    /** Draws the object. */
    public abstract void render(Graphics2D g);

    protected void move(double dt) {
        x += vx * dt;
        y += vy * dt;
    }

    public Rectangle2D getHitbox() {
        return new Rectangle2D.Double(x - width / 2, y - height / 2, width, height);
    }

    public boolean collidesWith(Entity other) {
        return getHitbox().intersects(other.getHitbox());
    }

    public boolean isOffScreen(double margin) {
        return y - height / 2 > Config.HEIGHT + margin || y + height / 2 < -margin
                || x + width / 2 < -margin || x - width / 2 > Config.WIDTH + margin;
    }

    public boolean isAlive() {
        return alive;
    }

    public void destroy() {
        alive = false;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
