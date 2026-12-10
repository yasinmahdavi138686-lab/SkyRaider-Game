package skyraid.awt;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import skyraid.awt.geom.Point2D;

public class RadialGradientPaint implements Paint {
    public final float cx, cy, radius;
    public final float[] stops;
    public final Color[] colors;

    public RadialGradientPaint(Point2D center, float radius, float[] stops, Color[] colors) {
        this.cx = (float) center.getX();
        this.cy = (float) center.getY();
        this.radius = Math.max(1f, radius);
        this.stops = stops;
        this.colors = colors;
    }

    Shader toShader(Canvas canvas) {
        int[] argb = new int[colors.length];
        for (int i = 0; i < colors.length; i++) argb[i] = colors[i].toArgb();
        RadialGradient shader = new RadialGradient(cx, cy, radius, argb, stops, Shader.TileMode.CLAMP);
        Matrix m = new Matrix();
        canvas.getMatrix(m);
        shader.setLocalMatrix(m);
        return shader;
    }
}
