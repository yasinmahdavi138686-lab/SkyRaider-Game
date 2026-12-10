package skyraid.entities.powerups;

import skyraid.entities.Player;

import skyraid.awt.Color;

public class ShieldPowerUp extends PowerUp {

    private static final double DURATION = 8;

    public ShieldPowerUp(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyTo(Player player) {
        player.activateShield(DURATION);
    }

    @Override
    public Color getColor() {
        return new Color(80, 220, 255);
    }

    @Override
    public String getSymbol() {
        return "S";
    }

    @Override
    public String getLabel() {
        return "SHIELD";
    }
}
