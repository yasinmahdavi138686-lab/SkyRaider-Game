package skyraid.world;

import skyraid.entities.enemies.Boss;
import skyraid.entities.enemies.Enemy;
import skyraid.entities.powerups.PowerUp;

/**
 * OBSERVER pattern: anyone interested in game events implements this.
 * The World just announces events; it doesn't care who is listening
 * (ScoreSystem counts points, SoundManager plays sounds...).
 * All methods are "default" so a listener only overrides what it needs.
 */
public interface GameEventListener {

    default void onPlayerFired() { }

    default void onEnemyHit(Enemy enemy) { }

    default void onEnemyDestroyed(Enemy enemy) { }

    default void onPlayerHit(int damage) { }

    default void onPlayerLifeLost(int livesLeft) { }

    default void onPowerUpCollected(PowerUp powerUp) { }

    default void onBombDetonated() { }

    default void onLevelStarted(int level) { }

    default void onBossSpawned(Boss boss) { }

    default void onBossDefeated(Boss boss) { }

    default void onLowFuel() { }
}
