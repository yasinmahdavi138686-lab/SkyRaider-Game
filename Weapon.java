package skyraid.weapons;

import skyraid.entities.Player;
import skyraid.world.World;

/**
 * STRATEGY pattern: the "shooting algorithm" of the player is an object.
 * The player only knows this interface, never the concrete weapon class.
 */
public interface Weapon {

    void fire(Player shooter, World world);

    double getCooldown();

    String getName();

    int getLevel();

    Weapon upgrade();

    Weapon downgrade();
}
