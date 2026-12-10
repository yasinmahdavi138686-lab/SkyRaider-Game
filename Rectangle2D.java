package skyraid.awt.geom;

import android.graphics.Path;

import skyraid.awt.Shape;

public abstract class Rectangle2D implements Shape {
    public abstract double getX();
    public abstract double getY();
    public abstract double getWidth();
    public abstract double getHeight();

    public boolean intersects(Rectangle2D other) {
        return getX() < other.getX() + other.getWidth()
                && getX() + getWidth() > other.getX()
                && getY() < other.getY() + other.getHeight()
                && getY() + getHeight() > other.getY();
    }

    @Override
    public Path toPath() {
        Path p = new Path();
        p.addRect((float) getX(), (float) getY(), (float) (getX() + getWidth()), (float) (getY() + getHeight()), Path.Direction.CW);
        return p;
    }

    public static class Double extends Rectangle2D {
        public double x, y, width, height;
        public Double(double x, double y, double width, double height) {
            this.x = x; this.y = y; this.width = width; this.height = height;
        }
        @Override public double getX() { return x; }
        @Override public double getY() { return y; }
        @Override public double getWidth() { return width; }
        @Override public double getHeight() { return height; }
    }
}
