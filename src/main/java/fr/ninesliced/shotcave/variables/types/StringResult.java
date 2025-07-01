package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariableParser;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class StringResult {
    private final VariableParser.CompiledExpression rawValue;

    public StringResult(ConfigurationSection section, String key, String defaultValue) {
        this(section == null ? null : section.getString(key, defaultValue), defaultValue);
    }

    public StringResult(String rawValue, String defaultValue) {
        this.rawValue = VariableParser.getCompiledExpression(rawValue == null ? defaultValue : rawValue);
    }

    public String get(VariablesPackage variablesPackage) {
        return this.rawValue.evaluate(variablesPackage);
    }
}
