package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class WeaponResult {
    private final StringResult rawValue;

    public WeaponResult(ConfigurationSection section, String key, String defaultWeaponId) {
        this.rawValue = new StringResult(section, key, defaultWeaponId);
    }

    public IWeapon get(VariablesPackage variablesPackage) {
        return WeaponConfigManager.getInstance().getWeapon(this.rawValue.get(variablesPackage));
    }
}
