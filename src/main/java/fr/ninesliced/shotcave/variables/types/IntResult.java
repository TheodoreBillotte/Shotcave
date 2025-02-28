package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariableParser;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class IntResult {
    private final String rawValue;
    private final boolean cached;
    private final int cache;

    public IntResult(ConfigurationSection section, String key, int defaultValue) {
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

        if (section.isInt(key)) {
            this.cache = section.getInt(key);
            this.cached = true;
            return;
        }

        int cache;
        boolean cached;

        try {
            cache = Integer.parseInt(this.rawValue);
            cached = true;
        } catch (NumberFormatException ignored) {
            cache = -1;
            cached = false;
        }

        this.cache = cache;
        this.cached = cached;
    }

    public int get(VariablesPackage variablesPackage) {
        if (this.cached)
            return this.cache;
        try {
            return Integer.parseInt(VariableParser.parse(this.rawValue, variablesPackage));
        } catch (NumberFormatException e) {
            return cache;
        }
    }

}
