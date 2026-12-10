package skyraid.weapons;

import skyraid.entities.Bullet;
import skyraid.world.World;

import skyraid.awt.Color;

/** Shared code for all weapons (avoids repeating the same fields 4 times). */
public abstract class AbstractWeapon implements Weapon {

    protected static final Color BLUE = new Color(90, 220, 255);
    protected static final Color GREEN = new Color(120, 255, 170);

    private final String name;
    private final double cooldown;
    private final int level;

    protected AbstractWeapon(String name, double cooldown, int level) {
        this.name = name;
        this.cooldown = cooldown;
        this.level = level;
    }

    protected void shoot(World world, double x, double y, double angleDeg, double speed, int damage, Color color) {
        world.addPlayerBullet(Bullet.fromPlayer(x, y, angleDeg, speed, damage, color));
    }

    @Override
    public double getCooldown() {
        return cooldown;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getLevel() {
        return level;
    }
}
