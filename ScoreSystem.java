package skyraid.world;

import skyraid.entities.enemies.Enemy;

/** Score + combo multiplier. Kill fast without getting hit to raise the multiplier (up to x8). */
public class ScoreSystem implements GameEventListener {

    private static final double COMBO_WINDOW = 2.0;
    private static final int MAX_MULTIPLIER = 8;

    private long score;
    private int chain;
    private int multiplier = 1;
    private int lastAward;
    private double comboTimer;

    @Override
    public void onEnemyDestroyed(Enemy enemy) {
        chain++;
        comboTimer = COMBO_WINDOW;
        multiplier = Math.min(MAX_MULTIPLIER, 1 + chain / 4);
        lastAward = enemy.getScoreValue() * multiplier;
        score += lastAward;
    }

    @Override
    public void onPlayerHit(int damage) {
        resetCombo();
    }

    @Override
    public void onPlayerLifeLost(int livesLeft) {
        resetCombo();
    }

    public void update(double dt) {
        if (comboTimer > 0) {
            comboTimer -= dt;
            if (comboTimer <= 0) resetCombo();
        }
    }

    private void resetCombo() {
        chain = 0;
        multiplier = 1;
        comboTimer = 0;
    }

    public void addBonus(long bonus) {
        score += bonus;
    }

    public long getScore() {
        return score;
    }

    public int getMultiplier() {
        return multiplier;
    }

    public int getLastAward() {
        return lastAward;
    }
}
