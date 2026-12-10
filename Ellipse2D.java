package skyraid.awt.geom;

import android.graphics.Path;
import android.graphics.RectF;

import skyraid.awt.Shape;

public class Ellipse2D {
    public static class Double implements Shape {
        public final double x, y, w, h;
        public Double(double x, double y, double w, double h) {
            this.x = x; this.y = y; this.w = w; this.h = h;
        }
        @Override public Path toPath() {
            Path p = new Path();
            p.addOval(new RectF((float) x, (float) y, (float) (x + w), (float) (y + h)), Path.Direction.CW);
            return p;
        }
    }
}
