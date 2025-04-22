package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Locale;

public class SoundResult {
    private final StringResult rawValue;
    private final Sound defaultValue;

    public SoundResult(ConfigurationSection section, String key, Sound defaultValue) {
        this.rawValue = new StringResult(section, key, null);
        this.defaultValue = defaultValue;
    }

    public Sound get(VariablesPackage variablesPackage) {
        String result = rawValue.get(variablesPackage);
        if (result == null)
            return defaultValue;
        try {
            return GameUtil.getSound(result.toLowerCase(Locale.ROOT));
        } catch (Exception ignored) {
            return defaultValue;
        }
    }
}
