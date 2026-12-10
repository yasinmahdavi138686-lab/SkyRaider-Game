package skyraid.entities.enemies;

import skyraid.core.Config;
import skyraid.util.MathUtil;

/**
 * FACTORY pattern: the only place that knows HOW to build each enemy
 * and how much stronger enemies get in higher levels.
 */
public final class EnemyFactory {

    private EnemyFactory() { }

    private static int scaled(int baseHealth, int level) {
        return (int) Math.round(baseHealth * (1 + 0.3 * (level - 1)));
    }

    public static Enemy create(EnemyType type, double x, double y, int level) {
        return switch (type) {
            case DRONE -> new Drone(x, y, scaled(20, level), MathUtil.rand(20, 70), MathUtil.rand(0, 2 * Math.PI));
            case GUNSHIP -> new Gunship(x, y, scaled(50, level));
            case KAMIKAZE -> new Kamikaze(x, y, scaled(18, level));
            case BOMBER -> new Bomber(x, y, scaled(160, level));
        };
    }

    /** Drones of a formation share the same wave, so they move together. */
    public static Enemy createFormationDrone(double x, double y, int level, double amplitude, double phase) {
        return new Drone(x, y, scaled(20, level), amplitude, phase);
    }

    public static Boss createBoss(int level) {
        return new Boss(Config.WIDTH / 2.0, -80, 1500 + 700 * (level - 1), level);
    }
}
