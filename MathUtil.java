package skyraid.util;

import java.util.Random;

/** Small math helpers used everywhere (static utility class). */
public final class MathUtil {

    private static final Random RNG = new Random();

    private MathUtil() { }

    public static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    public static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    public static double rand(double min, double max) {
        return min + RNG.nextDouble() * (max - min);
    }

    public static int randInt(int min, int maxInclusive) {
        return min + RNG.nextInt(maxInclusive - min + 1);
    }

    public static boolean chance(double probability) {
        return RNG.nextDouble() < probability;
    }

    /** Wraps an angle (radians) into the range -PI..PI. */
    public static double wrapAngle(double a) {
        while (a > Math.PI) a -= 2 * Math.PI;
        while (a < -Math.PI) a += 2 * Math.PI;
        return a;
    }
}
