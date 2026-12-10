package skyraid.states;

import skyraid.effects.Starfield;
import skyraid.ui.Draw;
import skyraid.util.HighScoreManager;

import skyraid.awt.Color;
import skyraid.awt.Graphics2D;
import skyraid.awt.event.KeyEvent;

public class GameOverState extends GameState {

    private final Starfield stars = new Starfield(120);
    private final long score;
    private final int level;
    private final boolean newRecord;
    private double time;

    public GameOverState(GameStateManager manager, long score, int level) {
        super(manager);
        this.score = score;
        this.level = level;
        this.newRecord = HighScoreManager.get().submit(score);
    }

    @Override
    public void update(double dt) {
        time += dt;
        stars.update(dt, 0.5);
        if (time < 1.0) return; // ignore keys for a moment so nobody skips by accident
        if (input().wasPressed(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE)) manager.set(new PlayState(manager));
        else if (input().wasPressed(KeyEvent.VK_ESCAPE)) manager.set(new MenuState(manager));
    }

    @Override
    public void render(Graphics2D g) {
        stars.render(g);
        Draw.glowCentered(g, "GAME OVER", Draw.HUGE, 250, new Color(255, 70, 100));
        Draw.centered(g, "FINAL SCORE", Draw.SMALL, 330, new Color(150, 170, 210));
        Draw.glowCentered(g, String.format("%,d", score), Draw.BIG, 380, Color.WHITE);
        Draw.centered(g, "REACHED LEVEL " + level, Draw.SMALL, 420, new Color(120, 220, 255));
        if (newRecord && ((int) (time * 3)) % 2 == 0) {
            Draw.glowCentered(g, "NEW HIGH SCORE!", Draw.MEDIUM, 480, new Color(255, 210, 90));
        }
        Draw.centered(g, "ENTER  -  PLAY AGAIN", Draw.SMALL, 580, Color.WHITE);
        Draw.centered(g, "ESC  -  MAIN MENU", Draw.SMALL, 610, new Color(255, 200, 80));
    }
}
