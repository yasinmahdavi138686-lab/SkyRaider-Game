package skyraid.weapons;

import skyraid.entities.Player;
import skyraid.world.World;

/** Level 1: a single laser. */
public class Blaster extends AbstractWeapon {

    public Blaster() {
        super("BLASTER", 0.16, 1);
    }

    @Override
    public void fire(Player p, World world) {
        shoot(world, p.getX(), p.getY() - 20, 0, 720, 10, BLUE);
    }

    @Override
    public Weapon upgrade() {
        return new TwinBlaster();
    }

    @Override
    public Weapon downgrade() {
        return this;
    }
}
