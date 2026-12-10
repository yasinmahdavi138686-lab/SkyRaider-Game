package skyraid.core;

import java.util.Arrays;

/**
 * Keeps track of the control state.
 * On Android the on-screen buttons call keyDown/keyUp.
 * isDown()     -> key is being held right now
 * wasPressed() -> key went down during this frame (one-shot actions)
 */
public class Input {

    private static final int KEY_COUNT = 512;
    private final boolean[] down = new boolean[KEY_COUNT];
    private final boolean[] pressed = new boolean[KEY_COUNT];

    public synchronized void keyDown(int code) {
        if (code < 0 || code >= KEY_COUNT) return;
        if (!down[code]) pressed[code] = true;
        down[code] = true;
    }

    public synchronized void keyUp(int code) {
        if (code >= 0 && code < KEY_COUNT) down[code] = false;
    }

    public synchronized boolean isDown(int... codes) {
        for (int c : codes) if (down[c]) return true;
        return false;
    }

    public synchronized boolean wasPressed(int... codes) {
        for (int c : codes) if (pressed[c]) return true;
        return false;
    }

    /** Called once after every logic update to clear the one-shot presses. */
    public synchronized void endFrame() {
        Arrays.fill(pressed, false);
    }
}
