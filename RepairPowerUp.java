package skyraid.entities.powerups;

import skyraid.entities.Player;

import skyraid.awt.Color;

public class RepairPowerUp extends PowerUp {

    private static final int AMOUNT = 35;

    public RepairPowerUp(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyTo(Player player) {
        player.repair(AMOUNT);
    }

    @Override
    public Color getColor() {
        return new Color(90, 255, 130);
    }

    @Override
    public String getSymbol() {
        return "+";
    }

    @Override
    public String getLabel() {
        return "REPAIR +" + AMOUNT;
    }
}
