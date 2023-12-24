package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.api.object.weapons.IGun;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class GunResult {
    private final WeaponResult rawValue;

    public GunResult(ConfigurationSection section, String key, String defaultGunId) {
        this.rawValue = new WeaponResult(section, key, defaultGunId);
    }

    public IGun get(VariablesPackage variablesPackage) {
        IWeapon weapon = rawValue.get(variablesPackage);
        if (weapon instanceof IGun)
            return (IGun) weapon;
        return null;
    }
}
