package skyraid.states;

import skyraid.core.Input;

import skyraid.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/**
 * Holds the states in a STACK.
 * push(Pause) puts the pause screen ON TOP of the game, pop() removes it,
 * so the game behind it is frozen but still visible.
 */
public class GameStateManager {

    private final Deque<GameState> stack = new ArrayDeque<>();
    private final Input input;

    public GameStateManager(Input input) {
        this.input = input;
        set(new MenuState(this));
    }

    public void set(GameState state) {
        stack.clear();
        stack.push(state);
        state.enter();
    }

    public void push(GameState state) {
        stack.push(state);
        state.enter();
    }

    public void pop() {
        if (stack.size() > 1) stack.pop();
    }

    public void update(double dt) {
        GameState top = stack.peek();
        if (top != null) top.update(dt); // only the top state is "alive"
    }

    public void render(Graphics2D g) {
        Iterator<GameState> it = stack.descendingIterator(); // bottom -> top
        while (it.hasNext()) it.next().render(g);
    }

    public Input getInput() {
        return input;
    }
}
