package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.SoundCategory;
import org.bukkit.configuration.ConfigurationSection;

public class SoundCategoryResult {
    private final StringResult rawValue;
    private final SoundCategory defaultValue;

    public SoundCategoryResult(ConfigurationSection section, String key, SoundCategory defaultValue) {
        this.rawValue = new StringResult(section, key, null);
        this.defaultValue = defaultValue;
    }

    public SoundCategory get(VariablesPackage variablesPackage) {
        String result = rawValue.get(variablesPackage);
        if (result == null)
            return defaultValue;
        try {
            return SoundCategory.valueOf(result);
        } catch (Exception ignored) {
            return defaultValue;
        }
    }
}
