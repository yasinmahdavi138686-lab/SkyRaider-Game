package skyraid.world;

import skyraid.audio.SoundManager;
import skyraid.core.Config;
import skyraid.core.Input;
import skyraid.effects.FloatingText;
import skyraid.effects.Particle;
import skyraid.effects.Shockwave;
import skyraid.effects.Starfield;
import skyraid.entities.Bullet;
import skyraid.entities.Entity;
import skyraid.entities.Player;
import skyraid.entities.enemies.Boss;
import skyraid.entities.enemies.Enemy;
import skyraid.entities.powerups.PowerUp;
import skyraid.entities.powerups.PowerUpFactory;
import skyraid.entities.powerups.RepairPowerUp;
import skyraid.entities.powerups.WeaponPowerUp;
import skyraid.ui.Draw;
import skyraid.ui.Hud;
import skyraid.util.MathUtil;

import skyraid.awt.Color;
import skyraid.awt.Graphics2D;
import skyraid.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The "game world": owns all objects, runs collisions and announces events.
 * It is the bridge between all the other classes.
 */
public class World {

    private final Player player;
    private final EntityGroup<Enemy> enemies = new EntityGroup<>();
    private final EntityGroup<Bullet> playerBullets = new EntityGroup<>();
    private final EntityGroup<Bullet> enemyBullets = new EntityGroup<>();
    private final EntityGroup<PowerUp> powerUps = new EntityGroup<>();
    private final EntityGroup<Entity> effects = new EntityGroup<>();
    private final List<GameEventListener> listeners = new ArrayList<>();
    private final ScoreSystem scoreSystem = new ScoreSystem();
    private final Starfield starfield = new Starfield(150);
    private final LevelDirector director;

    private Boss boss;
    private boolean gameOver;
    private double gameOverTimer;
    private double shake;
    private double flash;
    private double lowFuelTimer;
    private double bannerTime;
    private String bannerTitle = "";
    private String bannerSubtitle = "";

    public World(Input input) {
        player = new Player(Config.WIDTH / 2.0, Config.HEIGHT - 140, input);
        addListener(scoreSystem);
        addListener(SoundManager.get());
        director = new LevelDirector(this);
        director.startLevel(1);
    }

    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    private void notifyAll(Consumer<GameEventListener> event) {
        for (GameEventListener l : listeners) event.accept(l);
    }

    // =============================== UPDATE ===============================
    public void update(double dt) {
        starfield.update(dt, boss != null ? 0.6 : 1.0 + director.getLevel() * 0.1);

        if (!gameOver) {
            player.update(dt, this);
            director.update(dt);
            checkLowFuel(dt);
        }
        enemies.updateAll(dt, this);
        playerBullets.updateAll(dt, this);
        enemyBullets.updateAll(dt, this);
        powerUps.updateAll(dt, this);
        effects.updateAll(dt, this);

        if (!gameOver) handleCollisions();
        scoreSystem.update(dt);

        enemies.removeDead();
        playerBullets.removeDead();
        enemyBullets.removeDead();
        powerUps.removeDead();
        effects.removeDead();

        shake = Math.max(0, shake - dt * 30);
        flash = Math.max(0, flash - dt * 2.5);
        bannerTime -= dt;
        if (gameOver) gameOverTimer -= dt;
    }

    private void handleCollisions() {
        for (Bullet b : playerBullets) {
            if (!b.isAlive()) continue;
            for (Enemy e : enemies) {
                if (e.isAlive() && b.collidesWith(e)) {
                    b.destroy();
                    sparks(b.getX(), b.getY(), b.getColor());
                    damageEnemy(e, b.getDamage());
                    break;
                }
            }
        }
        for (Bullet b : enemyBullets) {
            if (b.isAlive() && b.collidesWith(player)) {
                b.destroy();
                hitPlayer(b.getDamage());
            }
        }
        for (Enemy e : enemies) {
            if (e.isAlive() && e.collidesWith(player)) {
                if (e != boss) damageEnemy(e, 9999);
                hitPlayer(30);
            }
        }
        for (PowerUp p : powerUps) {
            if (p.isAlive() && p.collidesWith(player)) {
                p.applyTo(player);          // POLYMORPHISM: each power-up does its own thing
                p.destroy();
                effects.add(new FloatingText(p.getX(), p.getY() - 10, p.getLabel(), p.getColor(), Draw.SMALL));
                effects.add(new Shockwave(p.getX(), p.getY(), 40, p.getColor()));
                notifyAll(l -> l.onPowerUpCollected(p));
            }
        }
    }

    public void damageEnemy(Enemy e, int damage) {
        if (!e.isAlive() || e.isDestroyed()) return;
        e.takeDamage(damage);
        if (e.isDestroyed()) killEnemy(e);
        else notifyAll(l -> l.onEnemyHit(e));
    }

    private void killEnemy(Enemy e) {
        e.destroy();
        notifyAll(l -> l.onEnemyDestroyed(e));
        explode(e.getX(), e.getY(), e.getThemeColor(),
                e.isBigExplosion() ? 110 : 40, e.isBigExplosion() ? 420 : 260);
        effects.add(new FloatingText(e.getX(), e.getY(), "+" + scoreSystem.getLastAward(), Color.WHITE, Draw.SMALL));

        if (e == boss) {
            onBossKilled();
        } else if (MathUtil.chance(e.getDropChance())) {
            powerUps.add(PowerUpFactory.randomDrop(e.getX(), e.getY()));
        }
    }

    private void onBossKilled() {
        Boss dead = boss;
        boss = null;
        for (int i = 0; i < 6; i++) {
            explode(dead.getX() + MathUtil.rand(-70, 70), dead.getY() + MathUtil.rand(-40, 40),
                    i % 2 == 0 ? new Color(255, 200, 80) : new Color(255, 80, 110), 60, 380);
        }
        enemyBullets.forEach(Entity::destroy);
        long bonus = 3000L * director.getLevel();
        scoreSystem.addBonus(bonus);
        powerUps.add(new WeaponPowerUp(dead.getX() - 30, dead.getY()));
        powerUps.add(new RepairPowerUp(dead.getX() + 30, dead.getY()));
        flash = 0.8;
        shake = 25;
        showBanner("STAGE CLEAR!", "BONUS +" + String.format("%,d", bonus), 3.5);
        notifyAll(l -> l.onBossDefeated(dead));
        director.onBossDefeated();
    }

    private void hitPlayer(int damage) {
        if (!player.canBeHit()) {
            if (player.hasShield()) sparks(player.getX(), player.getY() - 20, new Color(120, 230, 255));
            return;
        }
        player.takeDamage(damage);
        addShake(7);
        notifyAll(l -> l.onPlayerHit(damage));
        if (player.isDestroyed()) loseLife("SHIP DESTROYED!");
    }

    private void loseLife(String reason) {
        explode(player.getX(), player.getY(), new Color(120, 220, 255), 90, 380);
        player.loseLife();
        enemyBullets.forEach(Entity::destroy);
        int left = player.getLives();
        notifyAll(l -> l.onPlayerLifeLost(left));
        if (left <= 0) {
            gameOver = true;
            gameOverTimer = 2.5;
            showBanner("GAME OVER", "", 3);
        } else {
            showBanner(reason, left + (left == 1 ? " LIFE LEFT" : " LIVES LEFT"), 2);
        }
    }

    public void onPlayerOutOfFuel() {
        if (!gameOver) loseLife("OUT OF FUEL!");
    }

    private void checkLowFuel(double dt) {
        if (player.getFuelRatio() < 0.25) {
            lowFuelTimer -= dt;
            if (lowFuelTimer <= 0) {
                lowFuelTimer = 1.0;
                notifyAll(GameEventListener::onLowFuel);
            }
        } else {
            lowFuelTimer = 0;
        }
    }

    public void detonateBomb() {
        flash = 1;
        addShake(22);
        enemyBullets.forEach(Entity::destroy);
        effects.add(new Shockwave(player.getX(), player.getY(), Config.HEIGHT, new Color(255, 210, 130)));
        for (Enemy e : enemies) damageEnemy(e, e == boss ? 150 : 250);
        notifyAll(GameEventListener::onBombDetonated);
    }

    // =============================== EFFECTS ===============================
    public void explode(double x, double y, Color color, int count, double power) {
        for (int i = 0; i < count; i++) {
            double a = MathUtil.rand(0, Math.PI * 2);
            double s = MathUtil.rand(0.2, 1) * power;
            Color c = MathUtil.chance(0.25) ? new Color(255, 245, 210) : color;
            effects.add(new Particle(x, y, Math.cos(a) * s, Math.sin(a) * s,
                    MathUtil.rand(0.35, 0.9), MathUtil.rand(2, 6), c));
        }
        effects.add(new Shockwave(x, y, power * 0.18, color));
        addShake(power / 45);
    }

    private void sparks(double x, double y, Color color) {
        for (int i = 0; i < 4; i++) {
            effects.add(new Particle(x, y, MathUtil.rand(-120, 120), MathUtil.rand(-60, 120),
                    0.2, 3, color));
        }
    }

    public void addShake(double amount) {
        shake = Math.min(30, shake + amount);
    }

    public void showBanner(String title, String subtitle, double seconds) {
        bannerTitle = title;
        bannerSubtitle = subtitle;
        bannerTime = seconds;
    }

    // =============================== SPAWNING ===============================
    public void addPlayerBullet(Bullet b) {
        playerBullets.add(b);
    }

    public void addEnemyBullet(Bullet b) {
        enemyBullets.add(b);
    }

    public void addPowerUp(PowerUp p) {
        powerUps.add(p);
    }

    public void addEffect(Entity e) {
        effects.add(e);
    }

    public void spawnEnemy(Enemy e) {
        enemies.add(e);
    }

    public void spawnBoss(Boss b) {
        boss = b;
        enemies.add(b);
        showBanner("WARNING!", "MOTHERSHIP APPROACHING", 3);
        notifyAll(l -> l.onBossSpawned(b));
    }

    public void notifyPlayerFired() {
        notifyAll(GameEventListener::onPlayerFired);
    }

    public void notifyLevelStarted(int level) {
        notifyAll(l -> l.onLevelStarted(level));
    }

    // =============================== QUERIES ===============================
    public Enemy findNearestEnemy(double x, double y) {
        Enemy best = null;
        double bestDist = Double.MAX_VALUE;
        for (Enemy e : enemies) {
            if (!e.isAlive() || e.getY() < -10) continue;
            double d = Math.hypot(e.getX() - x, e.getY() - y);
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
        return best;
    }

    public Player getPlayer() {
        return player;
    }

    public ScoreSystem getScoreSystem() {
        return scoreSystem;
    }

    public Boss getBoss() {
        return boss;
    }

    public int getLevel() {
        return director.getLevel();
    }

    public double getLevelProgress() {
        return director.getProgress();
    }

    public int getEnemyCount() {
        return enemies.countAlive();
    }

    public boolean isGameOverReady() {
        return gameOver && gameOverTimer <= 0;
    }

    // =============================== RENDER ===============================
    public void render(Graphics2D g) {
        starfield.render(g);

        AffineTransform old = g.getTransform();
        if (shake > 0) g.translate(MathUtil.rand(-shake, shake) * 0.5, MathUtil.rand(-shake, shake) * 0.5);
        powerUps.renderAll(g);
        enemies.renderAll(g);
        playerBullets.renderAll(g);
        if (!gameOver) player.render(g);
        enemyBullets.renderAll(g);
        effects.renderAll(g);
        g.setTransform(old);

        if (flash > 0) {
            g.setColor(Draw.alpha(Color.WHITE, flash * 0.7));
            g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);
        }
        Hud.render(g, this);
        renderBanner(g);
    }

    private void renderBanner(Graphics2D g) {
        if (bannerTime <= 0) return;
        double a = Math.min(1, bannerTime * 2);
        Draw.glowCentered(g, bannerTitle, Draw.BIG, Config.HEIGHT * 0.42, Draw.alpha(new Color(120, 220, 255), a));
        if (!bannerSubtitle.isEmpty()) {
            Draw.centered(g, bannerSubtitle, Draw.SMALL, Config.HEIGHT * 0.42 + 36, Draw.alpha(Color.WHITE, a));
        }
    }
}
