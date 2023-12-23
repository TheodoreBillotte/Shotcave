package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariableParser;
import fr.theobosse.shotcave.variables.VariablesPackage;

public class StringResult {
    private final String rawValue;
    private final boolean cached;
    private final String cache;

    public StringResult(String rawValue) {
        this.rawValue = rawValue;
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
