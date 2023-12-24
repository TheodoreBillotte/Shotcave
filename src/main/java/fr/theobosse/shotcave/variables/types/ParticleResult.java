package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;

public class ParticleResult {
    private final StringResult rawValue;
    private final Particle defaultValue;

    public ParticleResult(ConfigurationSection section, String key, Particle defaultValue) {
        this.rawValue = new StringResult(section, key, null);
        this.defaultValue = defaultValue;
    }

    public Particle get(VariablesPackage variablesPackage) {
        String value = rawValue.get(variablesPackage);
        if (value == null)
            return defaultValue;
        try {
            return Particle.valueOf(value);
        } catch (Exception igonred) {
            return defaultValue;
        }
    }
}
