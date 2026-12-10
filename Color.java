package skyraid.awt;

/** Small stand-in for java.awt.Color, so the original drawing code stays intact. */
public class Color implements Paint {
    public static final Color WHITE = new Color(255, 255, 255);
    public static final Color BLACK = new Color(0, 0, 0);

    private final int r, g, b, a;

    public Color(int r, int g, int b) {
        this(r, g, b, 255);
    }

    public Color(int r, int g, int b, int a) {
        this.r = clamp(r);
        this.g = clamp(g);
        this.b = clamp(b);
        this.a = clamp(a);
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    public int getRed() { return r; }
    public int getGreen() { return g; }
    public int getBlue() { return b; }
    public int getAlpha() { return a; }

    public int toArgb() {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
