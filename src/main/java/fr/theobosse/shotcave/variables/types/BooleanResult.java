package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariableParser;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

public class BooleanResult {
    private final String rawValue;
    private final boolean cached;
    private final boolean cache;

    public BooleanResult(ConfigurationSection section, String key, boolean defaultValue) {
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

        boolean cache;
        boolean cached;

        if (VariableParser.isStatic(rawValue)) {
            cache = getBoolean(rawValue);
            cached = true;
        } else {
            cache = false;
            cached = false;
        }

        this.cache = cache;
        this.cached = cached;
    }

    private boolean getBoolean(String rawValue) {
        return rawValue.equalsIgnoreCase("true") || rawValue.equalsIgnoreCase("yes") || rawValue.equals("1");
    }

    public boolean get(VariablesPackage variablesPackage) {
        if (this.cached)
            return this.cache;
        String parsed = VariableParser.parse(this.rawValue, variablesPackage);
        return getBoolean(parsed);
    }
}
