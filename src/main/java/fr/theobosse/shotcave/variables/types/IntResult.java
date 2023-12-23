package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariableParser;
import fr.theobosse.shotcave.variables.VariablesPackage;

public class IntResult {
    private final String rawValue;
    private final boolean cached;
    private final int cache;

    public IntResult(String rawValue) {
        this.rawValue = rawValue;

        int cache;
        boolean cached;

        try {
            cache = Integer.parseInt(rawValue);
            cached = true;
        } catch (NumberFormatException ignored) {
            cache = 0;
            cached = false;
        }

        this.cache = cache;
        this.cached = cached;
    }

    public int get(VariablesPackage variablesPackage) {
        if (this.cached)
            return this.cache;
        return Integer.parseInt(VariableParser.parse(this.rawValue, variablesPackage));
    }

}
