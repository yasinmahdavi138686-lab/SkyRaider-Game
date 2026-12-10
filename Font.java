package skyraid.awt;

public class Font {
    public static final int PLAIN = 0;
    public static final int BOLD = 1;

    public final String name;
    public final int style;
    public final int size;

    public Font(String name, int style, int size) {
        this.name = name;
        this.style = style;
        this.size = size;
    }

    public boolean isMono() {
        return name != null && (name.toLowerCase().contains("consol") || name.toLowerCase().contains("mono"));
    }
}
