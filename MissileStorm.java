package skyraid.weapons;

import skyraid.entities.HomingMissile;
import skyraid.entities.Player;
import skyraid.world.World;

/** Level 4 (max): triple lasers + homing missiles that hunt enemies. */
public class MissileStorm extends AbstractWeapon {

    private boolean launchMissiles;

    public MissileStorm() {
        super("MISSILE STORM", 0.13, 4);
    }

    @Override
    public void fire(Player p, World world) {
        shoot(world, p.getX() - 10, p.getY() - 14, -3, 760, 10, BLUE);
        shoot(world, p.getX(), p.getY() - 20, 0, 760, 10, BLUE);
        shoot(world, p.getX() + 10, p.getY() - 14, 3, 760, 10, BLUE);
        launchMissiles = !launchMissiles;
        if (launchMissiles) {
            world.addPlayerBullet(new HomingMissile(p.getX() - 14, p.getY(), -35));
            world.addPlayerBullet(new HomingMissile(p.getX() + 14, p.getY(), 35));
        }
    }

    @Override
    public Weapon upgrade() {
        return this; // already the best
    }

    @Override
    public Weapon downgrade() {
        return new SpreadCannon();
    }
}
