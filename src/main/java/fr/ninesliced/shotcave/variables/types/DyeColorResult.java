package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.DyeColor;
import org.bukkit.configuration.ConfigurationSection;

public class DyeColorResult {
    private final StringResult rawValue;
    private final DyeColor defaultValue;

    public DyeColorResult(ConfigurationSection section, String key, DyeColor defaultValue) {
        this.rawValue = new StringResult(section, key, null);
        this.defaultValue = defaultValue;
    }

    public DyeColor get(VariablesPackage variablesPackage) {
        String result = rawValue.get(variablesPackage);
        if (result == null)
            return defaultValue;
        try {
            return DyeColor.valueOf(result);
        } catch (Exception ignored) {
            return defaultValue;
        }
    }
}
