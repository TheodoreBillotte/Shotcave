package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class WeaponResult {
    private final StringResult rawValue;

    public WeaponResult(ConfigurationSection section, String key, String defaultWeaponId) {
        this.rawValue = new StringResult(section, key, defaultWeaponId);
    }

    public IWeapon get(VariablesPackage variablesPackage) {
        return WeaponConfigManager.getWeaponStatic(this.rawValue.get(variablesPackage));
    }
}
