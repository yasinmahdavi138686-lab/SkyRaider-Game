package skyraid.weapons;

import skyraid.entities.Player;
import skyraid.world.World;

/** Level 2: two parallel lasers. */
public class TwinBlaster extends AbstractWeapon {

    public TwinBlaster() {
        super("TWIN BLASTER", 0.13, 2);
    }

    @Override
    public void fire(Player p, World world) {
        shoot(world, p.getX() - 9, p.getY() - 14, 0, 740, 9, BLUE);
        shoot(world, p.getX() + 9, p.getY() - 14, 0, 740, 9, BLUE);
    }

    @Override
    public Weapon upgrade() {
        return new SpreadCannon();
    }

    @Override
    public Weapon downgrade() {
        return new Blaster();
    }
}
