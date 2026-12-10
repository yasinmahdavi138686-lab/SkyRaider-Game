package skyraid.awt;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Shader;

public class GradientPaint implements Paint {
    public final float x1, y1, x2, y2;
    public final Color c1, c2;

    public GradientPaint(float x1, float y1, Color c1, float x2, float y2, Color c2) {
        this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2;
        this.c1 = c1; this.c2 = c2;
    }

    Shader toShader(Canvas canvas) {
        LinearGradient shader = new LinearGradient(
                x1, y1, x2, y2, c1.toArgb(), c2.toArgb(), Shader.TileMode.CLAMP);
        Matrix m = new Matrix();
        canvas.getMatrix(m);
        shader.setLocalMatrix(m);
        return shader;
    }
}
