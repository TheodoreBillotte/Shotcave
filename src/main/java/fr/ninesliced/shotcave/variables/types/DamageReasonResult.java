package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class DamageReasonResult {
    private final StringResult rawValue;
    private final DamageReason defaultValue;

    public DamageReasonResult(ConfigurationSection section, String key, DamageReason defaultValue) {
        this.rawValue = new StringResult(section, key, null);
        this.defaultValue = defaultValue;
    }

    public DamageReason get(VariablesPackage variablesPackage) {
        String value = rawValue.get(variablesPackage);
        if (value == null)
            return defaultValue;
        try {
            return DamageReason.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return defaultValue;
        }
    }
}
