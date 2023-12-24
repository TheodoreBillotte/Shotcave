package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.object.armor.Armor;
import fr.theobosse.shotcave.variables.VariablesPackage;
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
        return ArmorManager.getArmor(result);
    }
}
