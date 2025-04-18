package fr.ninesliced.shotcave.variables;

import java.util.function.Supplier;

public class VariableValue {
    private final String value;
    private final Supplier<String> supplier;

    public VariableValue(String value) {
        this.value = value;
        this.supplier = null;
    }

    public VariableValue(Supplier<String> supplier) {
        this.value = null;
        this.supplier = supplier;
    }

    public String getString() {
        if (this.supplier == null)
            return this.value;
        return this.supplier.get();
    }

    public Integer getInt() {
        return Integer.parseInt(getString());
    }

    public Double getDouble() {
        return Double.parseDouble(getString());
    }

    public Boolean getBoolean() {
        return Boolean.parseBoolean(getString());
    }

    public boolean isDynamic() {
        return this.supplier != null;
    }

    public boolean isStatic() {
        return this.supplier == null;
    }
}
