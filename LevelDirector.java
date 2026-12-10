package skyraid.world;

import skyraid.core.Config;
import skyraid.entities.enemies.EnemyFactory;
import skyraid.entities.enemies.EnemyType;
import skyraid.entities.powerups.FuelPowerUp;
import skyraid.util.MathUtil;

/**
 * Decides WHAT appears and WHEN: enemy waves, fuel drops, the boss fight,
 * and how the difficulty grows from level to level.
 */
public class LevelDirector {

    private static final double LEVEL_DURATION = 45;

    private final World world;
    private int level;
    private double levelTime;
    private double spawnTimer;
    private double fuelTimer;
    private double interlude;
    private boolean bossTriggered;

    public LevelDirector(World world) {
        this.world = world;
    }

    public void startLevel(int number) {
        level = number;
        levelTime = 0;
        spawnTimer = 2;
        fuelTimer = 6;
        interlude = 0;
        bossTriggered = false;
        world.showBanner("LEVEL " + number, number == 1 ? "GET READY, PILOT!" : "THE SKY GETS HOTTER...", 2.5);
        world.notifyLevelStarted(number);
    }

    public void update(double dt) {
        fuelTimer -= dt;
        if (fuelTimer <= 0) {
            world.addPowerUp(new FuelPowerUp(MathUtil.rand(40, Config.WIDTH - 40), -20));
            fuelTimer = MathUtil.rand(8, 12);
        }

        if (interlude > 0) {
            interlude -= dt;
            if (interlude <= 0) startLevel(level + 1);
            return;
        }
        if (bossTriggered) return;

        levelTime += dt;
        if (levelTime < LEVEL_DURATION) {
            spawnTimer -= dt;
            if (spawnTimer <= 0) {
                spawnWave();
                spawnTimer = Math.max(0.65, 2.0 - 0.15 * (level - 1) - levelTime * 0.012);
            }
        } else if (world.getEnemyCount() == 0) {
            bossTriggered = true;
            world.spawnBoss(EnemyFactory.createBoss(level));
        }
    }

    private void spawnWave() {
        int roll = MathUtil.randInt(1, 100);
        boolean veteran = level > 1;

        if ((veteran || levelTime > 25) && roll <= 12) {
            world.spawnEnemy(EnemyFactory.create(EnemyType.BOMBER, MathUtil.rand(80, Config.WIDTH - 80), -40, level));
        } else if ((veteran || levelTime > 12) && roll <= 32) {
            int count = 1 + (level >= 3 ? 1 : 0) + (MathUtil.chance(0.4) ? 1 : 0);
            for (int i = 0; i < count; i++) {
                world.spawnEnemy(EnemyFactory.create(EnemyType.GUNSHIP,
                        MathUtil.rand(50, Config.WIDTH - 50), -30 - i * 50, level));
            }
        } else if (roll <= 52) {
            int count = 2 + level / 2;
            for (int i = 0; i < count; i++) {
                world.spawnEnemy(EnemyFactory.create(EnemyType.KAMIKAZE,
                        MathUtil.rand(40, Config.WIDTH - 40), -30 - i * 40, level));
            }
        } else if (roll <= 78) {
            spawnVFormation();
        } else {
            double x = MathUtil.rand(80, Config.WIDTH - 80);
            double phase = MathUtil.rand(0, Math.PI * 2);
            for (int i = 0; i < 5; i++) {
                world.spawnEnemy(EnemyFactory.createFormationDrone(x, -30 - i * 40, level, 60, phase + i * 0.5));
            }
        }
    }

    private void spawnVFormation() {
        double cx = MathUtil.rand(130, Config.WIDTH - 130);
        double amplitude = MathUtil.rand(20, 50);
        double phase = MathUtil.rand(0, Math.PI * 2);
        int[][] offsets = {{0, 0}, {-40, -35}, {40, -35}, {-80, -70}, {80, -70}};
        for (int[] o : offsets) {
            world.spawnEnemy(EnemyFactory.createFormationDrone(cx + o[0], -30 + o[1], level, amplitude, phase));
        }
    }

    public void onBossDefeated() {
        interlude = 4.5;
    }

    public int getLevel() {
        return level;
    }

    public double getProgress() {
        return MathUtil.clamp(levelTime / LEVEL_DURATION, 0, 1);
    }
}
