package skyraid.entities.powerups;

import skyraid.util.MathUtil;

/** FACTORY: picks a random power-up using weighted chances. */
public final class PowerUpFactory {

    private PowerUpFactory() { }

    public static PowerUp randomDrop(double x, double y) {
        int roll = MathUtil.randInt(1, 100);
        if (roll <= 28) return new WeaponPowerUp(x, y);
        if (roll <= 52) return new FuelPowerUp(x, y);
        if (roll <= 72) return new RepairPowerUp(x, y);
        if (roll <= 85) return new ShieldPowerUp(x, y);
        if (roll <= 96) return new BombPowerUp(x, y);
        return new ExtraLifePowerUp(x, y);
    }
}
