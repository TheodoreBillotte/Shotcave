package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class StringListResult {
    private final List<StringResult> rawValues;
    private final List<String> defaultValue;

    public StringListResult(ConfigurationSection section, String key, List<String> defaultValue) {
        this.defaultValue = defaultValue;
        if (!section.contains(key) || !section.isList(key)) {
            this.rawValues = null;
            return;
        }
        this.rawValues = section.getStringList(key).stream().map(s -> new StringResult(s, null)).toList();
    }

    public List<String> get(VariablesPackage variablesPackage) {
        if (rawValues == null)
            return defaultValue;
        return rawValues.stream().map(s -> s.get(variablesPackage)).toList();
    }
}
