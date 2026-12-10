package skyraid.android;

import java.io.File;

/** Tiny hooks the game calls into Android (save file + leave the app). */
public final class AndroidBridge {
    public static volatile File filesDir;

    private static volatile Runnable onExit;

    private AndroidBridge() {}

    public static void setOnExit(Runnable r) { onExit = r; }

    public static void exit() {
        Runnable r = onExit;
        if (r != null) r.run();
    }
}
