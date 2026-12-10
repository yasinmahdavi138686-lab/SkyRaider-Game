package skyraid.states;

import skyraid.core.Config;
import skyraid.ui.Draw;

import skyraid.awt.Color;
import skyraid.awt.Graphics2D;
import skyraid.awt.event.KeyEvent;

/** Drawn ON TOP of the frozen PlayState (see GameStateManager.push). */
public class PauseState extends GameState {

    private double time;

    public PauseState(GameStateManager manager) {
        super(manager);
    }

    @Override
    public void update(double dt) {
        time += dt;
        if (input().wasPressed(KeyEvent.VK_P, KeyEvent.VK_ESCAPE, KeyEvent.VK_ENTER)) manager.pop();
        else if (input().wasPressed(KeyEvent.VK_Q)) manager.set(new MenuState(manager));
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(new Color(0, 0, 10, 170));
        g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);
        Draw.glowCentered(g, "PAUSED", Draw.BIG, 360, new Color(120, 220, 255));
        if (((int) (time * 2)) % 2 == 0) {
            Draw.centered(g, "P / ESC  -  RESUME", Draw.SMALL, 420, Color.WHITE);
        }
        Draw.centered(g, "Q  -  QUIT TO MENU", Draw.SMALL, 450, new Color(255, 200, 80));
    }
}
