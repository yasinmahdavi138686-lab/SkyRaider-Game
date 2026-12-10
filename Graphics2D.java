package skyraid.awt;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Typeface;

import skyraid.awt.geom.AffineTransform;

/**
 * The drawing surface the original game talks to.
 * Method names match Java2D so entity/state classes did not have to be rewritten.
 */
public class Graphics2D {
    private final Canvas canvas;
    private final android.graphics.Paint fill = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Paint stroke = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Paint text = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private Font font = new Font("sans", Font.PLAIN, 16);

    public Graphics2D(Canvas canvas) {
        this.canvas = canvas;
        fill.setStyle(android.graphics.Paint.Style.FILL);
        stroke.setStyle(android.graphics.Paint.Style.STROKE);
        stroke.setStrokeWidth(1f);
        text.setStyle(android.graphics.Paint.Style.FILL);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setTextSize(16f);
    }

    public void setColor(Color c) {
        int argb = c.toArgb();
        fill.setShader(null);
        fill.setColor(argb);
        stroke.setShader(null);
        stroke.setColor(argb);
        text.setShader(null);
        text.setColor(argb);
    }

    public void setPaint(Paint paint) {
        if (paint instanceof Color) {
            setColor((Color) paint);
            return;
        }
        android.graphics.Shader shader = null;
        if (paint instanceof GradientPaint) shader = ((GradientPaint) paint).toShader(canvas);
        else if (paint instanceof RadialGradientPaint) shader = ((RadialGradientPaint) paint).toShader(canvas);
        fill.setShader(shader);
    }

    public void setStroke(BasicStroke s) {
        stroke.setStrokeWidth(s.width);
    }

    public void setFont(Font f) {
        this.font = f;
        text.setTextSize(f.size);
        Typeface base = f.isMono() ? Typeface.MONOSPACE : Typeface.DEFAULT_BOLD;
        text.setTypeface(base);
    }

    public FontMetrics getFontMetrics() {
        return new FontMetrics(text);
    }

    public void drawString(String s, float x, float y) {
        canvas.drawText(s, x, y, text);
    }

    public void fillRect(int x, int y, int w, int h) {
        canvas.drawRect(x, y, x + w, y + h, fill);
    }

    public void drawLine(int x1, int y1, int x2, int y2) {
        canvas.drawLine(x1, y1, x2, y2, stroke);
    }

    public void fill(Shape shape) {
        canvas.drawPath(shape.toPath(), fill);
    }

    public void draw(Shape shape) {
        canvas.drawPath(shape.toPath(), stroke);
    }

    public void translate(double x, double y) {
        canvas.translate((float) x, (float) y);
    }

    public void scale(double sx, double sy) {
        canvas.scale((float) sx, (float) sy);
    }

    public void rotate(double radians) {
        canvas.rotate((float) Math.toDegrees(radians));
    }

    public AffineTransform getTransform() {
        Matrix m = new Matrix();
        canvas.getMatrix(m);
        return new AffineTransform(m);
    }

    public void setTransform(AffineTransform t) {
        canvas.setMatrix(t.matrix);
    }
}
