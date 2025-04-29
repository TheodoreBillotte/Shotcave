package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class BooleanResult {
    private final StringResult rawValue;

    public BooleanResult(ConfigurationSection section, String key, boolean defaultValue) {
        this.rawValue = new StringResult(section, key, Boolean.toString(defaultValue));
    }

    private boolean getBoolean(String rawValue) {
        return rawValue.equalsIgnoreCase("true") || rawValue.equalsIgnoreCase("yes") || rawValue.equals("1");
    }

    public boolean get(VariablesPackage variablesPackage) {
        return getBoolean(this.rawValue.get(variablesPackage));
    }
}
