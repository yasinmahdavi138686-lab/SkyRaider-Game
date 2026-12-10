package skyraid.entities.powerups;

import skyraid.entities.Entity;
import skyraid.entities.Player;
import skyraid.ui.Draw;
import skyraid.world.World;

import skyraid.awt.BasicStroke;
import skyraid.awt.Color;
import skyraid.awt.Font;
import skyraid.awt.Graphics2D;
import skyraid.awt.geom.AffineTransform;
import skyraid.awt.geom.Ellipse2D;
import skyraid.awt.geom.Path2D;

/**
 * ABSTRACT power-up: falls down, wobbles and glows.
 * Every subclass decides only WHAT happens when the player picks it up.
 */
public abstract class PowerUp extends Entity {

    private static final Font SYMBOL_FONT = new Font("Arial Black", Font.PLAIN, 14);
    private double time;

    protected PowerUp(double x, double y) {
        super(x, y, 28, 28);
        this.vy = 95;
    }

    /** POLYMORPHISM: each power-up does something different to the player. */
    public abstract void applyTo(Player player);

    public abstract Color getColor();

    public abstract String getSymbol();

    public abstract String getLabel();

    @Override
    public void update(double dt, World world) {
        time += dt;
        move(dt);
        x += Math.cos(time * 3) * 25 * dt;
        if (isOffScreen(30)) destroy();
    }

    @Override
    public void render(Graphics2D g) {
        Color c = getColor();
        double pulse = 0.5 + 0.5 * Math.sin(time * 6);
        AffineTransform old = g.getTransform();
        g.translate(x, y);

        double glow = 20 + pulse * 4;
        g.setColor(Draw.alpha(c, 0.18));
        g.fill(new Ellipse2D.Double(-glow, -glow, glow * 2, glow * 2));

        g.rotate(time * 1.5);
        Path2D hex = new Path2D.Double();
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            if (i == 0) hex.moveTo(Math.cos(a) * 14, Math.sin(a) * 14);
            else hex.lineTo(Math.cos(a) * 14, Math.sin(a) * 14);
        }
        hex.closePath();
        g.setColor(new Color(15, 15, 35, 220));
        g.fill(hex);
        g.setStroke(new BasicStroke(2.2f));
        g.setColor(c);
        g.draw(hex);
        g.setTransform(old);

        Draw.textCenteredAt(g, getSymbol(), SYMBOL_FONT, x, y + 5, Color.WHITE);
    }
}
