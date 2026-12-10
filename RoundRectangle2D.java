package skyraid.awt.geom;

import android.graphics.Path;
import android.graphics.RectF;

import skyraid.awt.Shape;

public class RoundRectangle2D {
    public static class Double implements Shape {
        public final double x, y, w, h, arcW, arcH;
        public Double(double x, double y, double w, double h, double arcW, double arcH) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.arcW = arcW; this.arcH = arcH;
        }
        @Override public Path toPath() {
            Path p = new Path();
            p.addRoundRect(new RectF((float) x, (float) y, (float) (x + w), (float) (y + h)),
                    (float) (arcW / 2.0), (float) (arcH / 2.0), Path.Direction.CW);
            return p;
        }
    }
}
