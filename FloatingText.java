package skyraid.effects;

import skyraid.entities.Entity;
import skyraid.ui.Draw;
import skyraid.world.World;

import skyraid.awt.Color;
import skyraid.awt.Font;
import skyraid.awt.Graphics2D;

/** Text that floats up and fades out (score popups, power-up names). */
public class FloatingText extends Entity {

    private final String text;
    private final Color color;
    private final Font font;
    private double life = 1.0;

    public FloatingText(double x, double y, String text, Color color, Font font) {
        super(x, y, 0, 0);
        this.text = text;
        this.color = color;
        this.font = font;
        this.vy = -55;
    }

    @Override
    public void update(double dt, World world) {
        life -= dt;
        move(dt);
        if (life <= 0) destroy();
    }

    @Override
    public void render(Graphics2D g) {
        Draw.textCenteredAt(g, text, font, x, y, Draw.alpha(color, Math.min(1, life * 1.6)));
    }
}
