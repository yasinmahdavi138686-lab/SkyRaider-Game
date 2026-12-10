package skyraid.entities.powerups;

import skyraid.entities.Player;

import skyraid.awt.Color;

/** The classic River Raid idea: collect fuel or your jet falls out of the sky! */
public class FuelPowerUp extends PowerUp {

    private static final double AMOUNT = 45;

    public FuelPowerUp(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyTo(Player player) {
        player.refuel(AMOUNT);
    }

    @Override
    public Color getColor() {
        return new Color(255, 200, 40);
    }

    @Override
    public String getSymbol() {
        return "F";
    }

    @Override
    public String getLabel() {
        return "FUEL";
    }
}
