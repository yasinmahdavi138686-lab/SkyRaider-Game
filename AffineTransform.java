package skyraid.awt.geom;

import android.graphics.Matrix;

/** Snapshot of the canvas transform, used like java.awt.geom.AffineTransform. */
public class AffineTransform {
    final Matrix matrix;

    public AffineTransform(Matrix matrix) {
        this.matrix = new Matrix(matrix);
    }
}
