package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Display;

public class BillboardResult {
    private final StringResult rawValue;
    private final Display.Billboard defaultValue;

    public BillboardResult(ConfigurationSection section, String billboard, Display.Billboard defaultValue) {
        this.rawValue = new StringResult(section, billboard, null);
        this.defaultValue = defaultValue;
    }

    public Display.Billboard get(VariablesPackage variablesPackage) {
        String value = rawValue.get(variablesPackage);
        if (value == null)
            return defaultValue;
        try {
            return Display.Billboard.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }
}
