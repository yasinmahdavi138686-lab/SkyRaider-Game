package skyraid.states;

import skyraid.core.Input;

import skyraid.awt.Graphics2D;

/**
 * STATE pattern: every screen of the game (menu, playing, pause, game over)
 * is its own class with its own update() and render().
 */
public abstract class GameState {

    protected final GameStateManager manager;

    protected GameState(GameStateManager manager) {
        this.manager = manager;
    }

    protected Input input() {
        return manager.getInput();
    }

    /** Called once when the state becomes active. */
    public void enter() { }

    public abstract void update(double dt);

    public abstract void render(Graphics2D g);
}
