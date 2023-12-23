package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariableParser;
import fr.theobosse.shotcave.variables.VariablesPackage;

public class BooleanResult {
    private final String rawValue;
    private final boolean cached;
    private final boolean cache;

    public BooleanResult(String rawValue) {
        this.rawValue = rawValue;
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
            return getBoolean(VariableParser.parse(this.rawValue, variablesPackage));
        }
}
