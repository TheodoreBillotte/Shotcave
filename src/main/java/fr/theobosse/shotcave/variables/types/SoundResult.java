package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;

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
            return Sound.valueOf(result);
        } catch (Exception ignored) {
            return defaultValue;
        }
    }
}
