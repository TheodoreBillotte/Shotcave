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

    public String getValue() {
        if (this.supplier == null)
            return this.value;
        return this.supplier.get();
    }

    public boolean isDynamic() {
        return this.supplier != null;
    }

    public boolean isStatic() {
        return this.supplier == null;
    }
}
