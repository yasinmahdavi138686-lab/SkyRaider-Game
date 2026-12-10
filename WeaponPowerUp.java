package skyraid.entities.powerups;

import skyraid.entities.Player;

import skyraid.awt.Color;

public class WeaponPowerUp extends PowerUp {

    public WeaponPowerUp(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyTo(Player player) {
        player.upgradeWeapon();
    }

    @Override
    public Color getColor() {
        return new Color(255, 90, 220);
    }

    @Override
    public String getSymbol() {
        return "W";
    }

    @Override
    public String getLabel() {
        return "WEAPON UP!";
    }
}
