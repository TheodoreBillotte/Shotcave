package fr.bytebroth.shotcave.variables.types;

import fr.bytebroth.shotcave.api.object.weapons.IWeapon;
import fr.bytebroth.shotcave.manager.WeaponConfigManager;
import fr.bytebroth.shotcave.variables.VariablesPackage;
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
