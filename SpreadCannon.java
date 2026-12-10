package skyraid.weapons;

import skyraid.entities.Player;
import skyraid.world.World;

/** Level 3: a 5-way fan of shots. */
public class SpreadCannon extends AbstractWeapon {

    private static final double[] ANGLES = {-22, -10, 0, 10, 22};

    public SpreadCannon() {
        super("SPREAD CANNON", 0.17, 3);
    }

    @Override
    public void fire(Player p, World world) {
        for (double angle : ANGLES) {
            shoot(world, p.getX(), p.getY() - 18, angle, 700, 8, GREEN);
        }
    }

    @Override
    public Weapon upgrade() {
        return new MissileStorm();
    }

    @Override
    public Weapon downgrade() {
        return new TwinBlaster();
    }
}
