package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariableParser;
import fr.theobosse.shotcave.variables.VariablesPackage;

public class DoubleResult {
    private final String rawValue;
    private final boolean cached;
    private final double cache;

    public DoubleResult(String rawValue) {
        this.rawValue = rawValue;
        double cache;
        boolean cached;
        try {
            cache = Double.parseDouble(rawValue);
            cached = true;
        } catch (NumberFormatException | NullPointerException ignored) {
            cache = 0;
            cached = false;
        }
        this.cache = cache;
        this.cached = cached;
    }

    public double get(VariablesPackage variablesPackage) {
        if (this.cached)
            return this.cache;
        return Double.parseDouble(VariableParser.parse(this.rawValue, variablesPackage));
    }

}
