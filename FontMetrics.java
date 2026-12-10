package skyraid.awt;

import android.graphics.Paint;

public final class FontMetrics {
    private final Paint paint;

    public FontMetrics(Paint paint) {
        this.paint = paint;
    }

    public int stringWidth(String s) {
        if (s == null || s.isEmpty()) return 0;
        return (int) Math.ceil(paint.measureText(s));
    }
}
