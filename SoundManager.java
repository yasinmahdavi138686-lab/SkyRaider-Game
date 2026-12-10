package skyraid.audio;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import skyraid.entities.enemies.Boss;
import skyraid.entities.enemies.Enemy;
import skyraid.entities.powerups.PowerUp;
import skyraid.util.MathUtil;
import skyraid.world.GameEventListener;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleBinaryOperator;

/**
 * Retro sound effects GENERATED WITH MATH (no audio files needed!).
 * SINGLETON (one sound system) + OBSERVER (it listens to game events).
 * Playback uses Android AudioTrack instead of javax.sound.
 */
public final class SoundManager implements GameEventListener {

    public enum Sfx { SHOOT, HIT, PLAYER_HIT, EXPLOSION, BIG_EXPLOSION, POWERUP, BOMB, LEVEL_START, ALARM }

    private static final int RATE = 22050;
    private static final SoundManager INSTANCE = new SoundManager();

    private final Map<Sfx, AudioTrack[]> clips = new EnumMap<>(Sfx.class);
    private final Map<Sfx, Integer> nextVoice = new EnumMap<>(Sfx.class);
    private boolean available = true;
    private boolean muted;

    private SoundManager() {
        try {
            for (Sfx sfx : Sfx.values()) {
                byte[] pcm = generate(sfx);
                int voices = (sfx == Sfx.SHOOT || sfx == Sfx.EXPLOSION) ? 4 : (sfx == Sfx.HIT ? 3 : 2);
                AudioTrack[] arr = new AudioTrack[voices];
                for (int i = 0; i < voices; i++) arr[i] = track(pcm);
                clips.put(sfx, arr);
                nextVoice.put(sfx, 0);
            }
        } catch (Exception | LinkageError e) {
            available = false;
        }
    }

    private static AudioTrack track(byte[] pcm) {
        AudioTrack t = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.length)
                .build();
        t.write(pcm, 0, pcm.length);
        return t;
    }

    public static SoundManager get() {
        return INSTANCE;
    }

    public void play(Sfx sfx) {
        if (!available || muted) return;
        AudioTrack[] arr = clips.get(sfx);
        if (arr == null) return;
        int i = nextVoice.get(sfx);
        nextVoice.put(sfx, (i + 1) % arr.length);
        AudioTrack c = arr[i];
        c.pause();
        c.setPlaybackHeadPosition(0);
        c.play();
    }

    public void toggleMute() {
        muted = !muted;
    }

    public boolean isMuted() {
        return muted;
    }

    @Override public void onPlayerFired() { play(Sfx.SHOOT); }
    @Override public void onEnemyHit(Enemy e) { play(Sfx.HIT); }
    @Override public void onEnemyDestroyed(Enemy e) { play(e.isBigExplosion() ? Sfx.BIG_EXPLOSION : Sfx.EXPLOSION); }
    @Override public void onPlayerHit(int damage) { play(Sfx.PLAYER_HIT); }
    @Override public void onPlayerLifeLost(int livesLeft) { play(Sfx.BIG_EXPLOSION); }
    @Override public void onPowerUpCollected(PowerUp p) { play(Sfx.POWERUP); }
    @Override public void onBombDetonated() { play(Sfx.BOMB); }
    @Override public void onLevelStarted(int level) { play(Sfx.LEVEL_START); }
    @Override public void onBossSpawned(Boss b) { play(Sfx.ALARM); }
    @Override public void onLowFuel() { play(Sfx.ALARM); }

    private static byte[] generate(Sfx sfx) {
        return switch (sfx) {
            case SHOOT -> synth(0.07, (t, p) -> square(t, 1100 - 600 * p) * 0.10 * (1 - p));
            case HIT -> synth(0.05, (t, p) -> noise() * 0.18 * (1 - p));
            case PLAYER_HIT -> synth(0.25, (t, p) -> (square(t, 180 - 100 * p) * 0.3 + noise() * 0.2) * (1 - p));
            case EXPLOSION -> synth(0.45, (t, p) -> (noise() * 0.5 + Math.sin(2 * Math.PI * 60 * t) * 0.3) * Math.pow(1 - p, 2));
            case BIG_EXPLOSION -> synth(1.3, (t, p) -> (noise() * 0.6 + Math.sin(2 * Math.PI * (55 - 25 * p) * t) * 0.5) * Math.pow(1 - p, 1.6));
            case POWERUP -> synth(0.35, (t, p) -> Math.sin(2 * Math.PI * (500 + 700 * p) * t) * 0.3 * (1 - p * 0.5));
            case BOMB -> synth(1.0, (t, p) -> (Math.sin(2 * Math.PI * (400 - 330 * p) * t) * 0.4 + noise() * 0.4 * p) * (1 - p));
            case LEVEL_START -> synth(0.6, (t, p) -> square(t, p < 0.33 ? 523 : p < 0.66 ? 659 : 784) * 0.13 * (1 - 0.5 * p));
            case ALARM -> synth(0.22, (t, p) -> square(t, p < 0.5 ? 880 : 660) * 0.11);
        };
    }

    private static byte[] synth(double seconds, DoubleBinaryOperator wave) {
        int n = (int) (RATE * seconds);
        byte[] out = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double p = (double) i / n;
            double env = Math.min(1, Math.min(i / (RATE * 0.003), (n - i) / (RATE * 0.005)));
            double v = MathUtil.clamp(wave.applyAsDouble(t, p), -1, 1) * env;
            short s = (short) (v * 32767);
            out[2 * i] = (byte) (s & 0xff);
            out[2 * i + 1] = (byte) ((s >> 8) & 0xff);
        }
        return out;
    }

    private static double square(double t, double freq) {
        return Math.sin(2 * Math.PI * freq * t) >= 0 ? 1 : -1;
    }

    private static double noise() {
        return ThreadLocalRandom.current().nextDouble(-1, 1);
    }
}
