package skyraid.states;

import skyraid.audio.SoundManager;
import skyraid.core.Config;
import skyraid.effects.Starfield;
import skyraid.entities.Player;
import skyraid.ui.Draw;
import skyraid.util.HighScoreManager;

import skyraid.awt.Color;
import skyraid.awt.Graphics2D;
import skyraid.awt.event.KeyEvent;
import skyraid.awt.geom.AffineTransform;
import skyraid.awt.geom.RoundRectangle2D;

public class MenuState extends GameState {

    private static final Color LABEL = new Color(150, 170, 210);
    private final Starfield stars = new Starfield(170);
    private final Player showcase = new Player(Config.WIDTH / 2.0, 370, null);
    private double time;

    public MenuState(GameStateManager manager) {
        super(manager);
        SoundManager.get(); // warm up the sound system while on the menu
    }

    @Override
    public void update(double dt) {
        time += dt;
        stars.update(dt, 1.6);
        showcase.idleAnimate(dt);
        if (input().wasPressed(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE)) manager.set(new PlayState(manager));
        if (input().wasPressed(KeyEvent.VK_M)) SoundManager.get().toggleMute();
        if (input().wasPressed(KeyEvent.VK_ESCAPE)) skyraid.android.AndroidBridge.exit();
    }

    @Override
    public void render(Graphics2D g) {
        stars.render(g);
        Draw.glowCentered(g, "SKY RAIDER", Draw.HUGE, 200, new Color(90, 210, 255));
        Draw.centered(g, "R I V E R   R A I D   R E B O R N", Draw.SMALL, 240, new Color(255, 120, 210));

        AffineTransform old = g.getTransform();
        g.translate(Config.WIDTH / 2.0, 370 + Math.sin(time * 2) * 8);
        g.scale(2.2, 2.2);
        g.translate(-Config.WIDTH / 2.0, -370);
        showcase.render(g);
        g.setTransform(old);

        if (((int) (time * 2.5)) % 2 == 0) {
            Draw.glowCentered(g, "PRESS ENTER TO START", Draw.MEDIUM, 500, Color.WHITE);
        }

        g.setColor(new Color(255, 255, 255, 18));
        g.fill(new RoundRectangle2D.Double(130, 530, 340, 150, 16, 16));
        String[][] controls = {
                {"MOVE", "ARROWS / WASD"}, {"FIRE", "SPACE (hold)"}, {"BOMB", "B"},
                {"PAUSE", "P / ESC"}, {"SOUND", "M  (" + (SoundManager.get().isMuted() ? "OFF" : "ON") + ")"}
        };
        for (int i = 0; i < controls.length; i++) {
            double y = 560 + i * 26;
            Draw.text(g, controls[i][0], Draw.SMALL, 155, y, new Color(255, 200, 80));
            Draw.textRight(g, controls[i][1], Draw.SMALL, 445, y, Color.WHITE);
        }

        Draw.centered(g, "HIGH SCORE  " + String.format("%,d", HighScoreManager.get().getHighScore()),
                Draw.SMALL, 718, new Color(255, 210, 90));
        Draw.centered(g, "Collect F to refuel - don't run out of fuel!", Draw.TINY, 745, LABEL);
        Draw.centered(g, "OOP Final Project  |  Developed by Yasin Mahdavi", Draw.TINY, 780, LABEL);
    }
}
