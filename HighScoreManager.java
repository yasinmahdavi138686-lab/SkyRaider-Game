package skyraid.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import skyraid.android.AndroidBridge;

/**
 * Saves the best score to app storage.
 * Singleton: only one instance exists in the whole program.
 */
public final class HighScoreManager {

    private static final HighScoreManager INSTANCE = new HighScoreManager();
    private long highScore;

    private HighScoreManager() {
        load();
    }

    public static HighScoreManager get() {
        return INSTANCE;
    }

    private File file() {
        File dir = AndroidBridge.filesDir;
        if (dir == null) return null;
        return new File(dir, "skyraider_highscore.txt");
    }

    private void load() {
        try {
            File f = file();
            if (f != null && f.exists()) {
                highScore = Long.parseLong(Files.readString(f.toPath()).trim());
            }
        } catch (IOException | NumberFormatException e) {
            highScore = 0;
        }
    }

    private void save() {
        try {
            File f = file();
            if (f == null) return;
            Files.writeString(f.toPath(), Long.toString(highScore));
        } catch (IOException ignored) {
        }
    }

    /** @return true if this score is a new record. */
    public boolean submit(long score) {
        if (score > highScore) {
            highScore = score;
            save();
            return true;
        }
        return false;
    }

    public long getHighScore() {
        return highScore;
    }
}
