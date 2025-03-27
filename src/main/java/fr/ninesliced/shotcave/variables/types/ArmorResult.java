package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.object.armor.Armor;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class ArmorResult {
    private final StringResult rawValue;

    public ArmorResult(ConfigurationSection section, String key, String defaultArmorId) {
        this.rawValue = new StringResult(section, key, defaultArmorId);
    }

    public Armor get(VariablesPackage variablesPackage) {
        String result = rawValue.get(variablesPackage);
        if (result == null)
            return null;
        return ArmorManager.getInstance().getArmor(result);
    }
}
