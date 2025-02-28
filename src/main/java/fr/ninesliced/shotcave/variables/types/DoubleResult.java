package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariableParser;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class DoubleResult {
    private final String rawValue;
    private final boolean cached;
    private final double cache;

    public DoubleResult(ConfigurationSection section, String key, double defaultValue) {
        if (!section.contains(key)) {
            this.cache = defaultValue;
            this.cached = true;
            this.rawValue = null;
            return;
        }

        this.rawValue = section.getString(key);
        if (rawValue == null) {
            this.cache = defaultValue;
            this.cached = true;
            return;
        }

        if (section.isDouble(key)) {
            this.cache = section.getDouble(key);
            this.cached = true;
            return;
        }

        double cache;
        boolean cached;

        try {
            cache = Double.parseDouble(this.rawValue);
            cached = true;
        } catch (NumberFormatException ignored) {
            cache = -1;
            cached = false;
        }

        this.cache = cache;
        this.cached = cached;
    }

    public double get(VariablesPackage variablesPackage) {
        if (this.cached)
            return this.cache;
        try {
            return Double.parseDouble(VariableParser.parse(this.rawValue, variablesPackage));
        } catch (NumberFormatException e) {
            return cache;
        }
    }

}
