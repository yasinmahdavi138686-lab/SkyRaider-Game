package skyraid.awt.geom;

import android.graphics.Path;

import java.util.ArrayList;
import java.util.List;

import skyraid.awt.Shape;

public class Path2D {
    public static class Double implements Shape {
        private final List<float[]> ops = new ArrayList<>();

        public void moveTo(double x, double y) { ops.add(new float[]{0, (float) x, (float) y}); }
        public void lineTo(double x, double y) { ops.add(new float[]{1, (float) x, (float) y}); }
        public void closePath() { ops.add(new float[]{2, 0, 0}); }

        @Override
        public Path toPath() {
            Path p = new Path();
            for (float[] op : ops) {
                if (op[0] == 0) p.moveTo(op[1], op[2]);
                else if (op[0] == 1) p.lineTo(op[1], op[2]);
                else p.close();
            }
            return p;
        }
    }
}
