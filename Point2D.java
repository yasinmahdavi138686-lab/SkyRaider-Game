package skyraid.awt.geom;

public class Point2D {
    public static class Double extends Point2D {
        public double x, y;
        public Double(double x, double y) { this.x = x; this.y = y; }
        @Override public double getX() { return x; }
        @Override public double getY() { return y; }
    }
    public double getX() { return 0; }
    public double getY() { return 0; }
}
