package skyraid.entities;

/** INTERFACE: a contract for anything that has health and can be hurt. */
public interface Damageable {

    void takeDamage(int amount);

    int getHealth();

    int getMaxHealth();

    /** Default method: shared behaviour written once inside the interface. */
    default boolean isDestroyed() {
        return getHealth() <= 0;
    }
}
