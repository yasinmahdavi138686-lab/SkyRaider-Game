package skyraid.states;

import skyraid.audio.SoundManager;
import skyraid.world.World;

import skyraid.awt.Graphics2D;
import skyraid.awt.event.KeyEvent;

public class PlayState extends GameState {

    private World world;

    public PlayState(GameStateManager manager) {
        super(manager);
    }

    @Override
    public void enter() {
        world = new World(input());
    }

    @Override
    public void update(double dt) {
        if (input().wasPressed(KeyEvent.VK_P, KeyEvent.VK_ESCAPE)) {
            manager.push(new PauseState(manager));
            return;
        }
        if (input().wasPressed(KeyEvent.VK_M)) SoundManager.get().toggleMute();

        world.update(dt);
        if (world.isGameOverReady()) {
            manager.set(new GameOverState(manager, world.getScoreSystem().getScore(), world.getLevel()));
        }
    }

    @Override
    public void render(Graphics2D g) {
        world.render(g);
    }
}
