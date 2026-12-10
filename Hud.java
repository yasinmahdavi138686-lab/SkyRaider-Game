package skyraid.ui;

import skyraid.core.Config;
import skyraid.entities.Player;
import skyraid.entities.enemies.Boss;
import skyraid.util.HighScoreManager;
import skyraid.world.ScoreSystem;
import skyraid.world.World;

import skyraid.awt.Color;
import skyraid.awt.GradientPaint;
import skyraid.awt.Graphics2D;
import skyraid.awt.geom.Path2D;

/** Heads-up display: score, combo, level, health, fuel, lives, bombs, boss bar. */
public final class Hud {

    private static final Color LABEL = new Color(150, 170, 210);
    private static final Color GOLD = new Color(255, 210, 90);

    private Hud() { }

    public static void render(Graphics2D g, World world) {
        int w = Config.WIDTH;
        int h = Config.HEIGHT;
        Player p = world.getPlayer();
        ScoreSystem score = world.getScoreSystem();
        double time = System.nanoTime() / 1e9;

        // ---- top bar ----
        g.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 190), 0, 64, new Color(0, 0, 0, 0)));
        g.fillRect(0, 0, w, 64);

        Draw.text(g, "SCORE", Draw.TINY, 16, 18, LABEL);
        Draw.text(g, String.format("%,d", score.getScore()), Draw.MONO_BIG, 16, 42, Color.WHITE);
        if (score.getMultiplier() > 1) {
            double pulse = 0.6 + 0.4 * Math.sin(time * 10);
            Draw.text(g, "x" + score.getMultiplier() + " COMBO", Draw.SMALL, 16, 62,
                    Draw.alpha(new Color(255, 90, 200), pulse));
        }

        long hi = Math.max(HighScoreManager.get().getHighScore(), score.getScore());
        Draw.centered(g, "HI-SCORE", Draw.TINY, 18, LABEL);
        Draw.centered(g, String.format("%,d", hi), Draw.SMALL, 37, GOLD);
        Draw.bar(g, w / 2.0 - 60, 46, 120, 4, world.getLevelProgress(), new Color(90, 200, 255), null);

        Draw.textRight(g, "LEVEL", Draw.TINY, w - 16, 18, LABEL);
        Draw.textRight(g, String.valueOf(world.getLevel()), Draw.MONO_BIG, w - 16, 42, Color.WHITE);

        Boss boss = world.getBoss();
        if (boss != null && boss.isAlive()) {
            Draw.bar(g, 40, 84, w - 80, 10, boss.getHealthRatio(), new Color(255, 60, 90),
                    "MOTHERSHIP  -  PHASE " + boss.getPhase());
        }

        // ---- bottom bar ----
        g.setPaint(new GradientPaint(0, h - 76, new Color(0, 0, 0, 0), 0, h, new Color(0, 0, 0, 210)));
        g.fillRect(0, h - 76, w, 76);

        double hp = p.getHealthRatio();
        Color hpColor = hp > 0.6 ? new Color(90, 255, 140) : hp > 0.3 ? new Color(255, 210, 60) : new Color(255, 70, 70);
        Draw.bar(g, 16, h - 48, 180, 10, hp, hpColor, "HULL");

        boolean lowFuel = p.getFuelRatio() < 0.25;
        boolean blink = lowFuel && ((int) (time * 4)) % 2 == 0;
        Draw.bar(g, 16, h - 22, 180, 10, p.getFuelRatio(),
                blink ? new Color(255, 50, 50) : new Color(255, 200, 40), lowFuel ? "FUEL LOW!" : "FUEL");

        Draw.textRight(g, p.getWeapon().getName() + "  LV." + p.getWeapon().getLevel(),
                Draw.SMALL, w - 16, h - 44, new Color(255, 130, 230));

        for (int i = 0; i < p.getLives(); i++) {
            drawMiniShip(g, w - 26 - i * 22, h - 20);
        }
        Draw.textRight(g, "BOMB x" + p.getBombs(), Draw.SMALL, w - 30 - Player.MAX_LIVES * 22, h - 14,
                new Color(255, 140, 70));
    }

    private static void drawMiniShip(Graphics2D g, double cx, double cy) {
        Path2D s = new Path2D.Double();
        s.moveTo(cx, cy - 9);
        s.lineTo(cx + 8, cy + 6);
        s.lineTo(cx, cy + 3);
        s.lineTo(cx - 8, cy + 6);
        s.closePath();
        g.setColor(new Color(120, 220, 255));
        g.fill(s);
    }
}
