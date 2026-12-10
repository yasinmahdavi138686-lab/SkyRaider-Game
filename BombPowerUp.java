package skyraid.entities.powerups;

import skyraid.entities.Player;

import skyraid.awt.Color;

public class BombPowerUp extends PowerUp {

    public BombPowerUp(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyTo(Player player) {
        player.addBomb();
    }

    @Override
    public Color getColor() {
        return new Color(255, 120, 60);
    }

    @Override
    public String getSymbol() {
        return "B";
    }

    @Override
    public String getLabel() {
        return "+1 BOMB";
    }
}
