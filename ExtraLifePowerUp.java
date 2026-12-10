package skyraid.entities.powerups;

import skyraid.entities.Player;

import skyraid.awt.Color;

public class ExtraLifePowerUp extends PowerUp {

    public ExtraLifePowerUp(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyTo(Player player) {
        player.addLife();
    }

    @Override
    public Color getColor() {
        return new Color(255, 255, 255);
    }

    @Override
    public String getSymbol() {
        return "1";
    }

    @Override
    public String getLabel() {
        return "1UP!";
    }
}
