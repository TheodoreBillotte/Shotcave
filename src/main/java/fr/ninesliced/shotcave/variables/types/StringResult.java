package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariableParser;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class StringResult {
    private final String rawValue;
    private final boolean cached;
    private final String cache;

    public StringResult(ConfigurationSection section, String key, String defaultValue) {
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

        String cache;
        boolean cached;

        if (VariableParser.isStatic(rawValue)) {
            cache = rawValue;
            cached = true;
        } else {
            cache = null;
            cached = false;
        }

        this.cache = cache;
        this.cached = cached;
    }

    public StringResult(String rawValue, String defaultValue) {
        this.rawValue = rawValue;
        if (rawValue == null) {
            this.cache = defaultValue;
            this.cached = true;
            return;
        }

        String cache;
        boolean cached;

        if (VariableParser.isStatic(rawValue)) {
            cache = rawValue;
            cached = true;
        } else {
            cache = null;
            cached = false;
        }

        this.cache = cache;
        this.cached = cached;
    }

    public String get(VariablesPackage variablesPackage) {
        if (this.cached)
            return this.cache;
        return VariableParser.parse(this.rawValue, variablesPackage);
    }
}
