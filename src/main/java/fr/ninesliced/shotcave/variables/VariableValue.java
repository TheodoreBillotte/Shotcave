package fr.ninesliced.shotcave.variables;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class VariableValue {
    private String value;
    private Supplier<String> getter;
    private Consumer<String> setter;

    public VariableValue(String value) {
        this.value = value;
        this.getter = null;
        this.setter = null;
    }

    public VariableValue(Supplier<String> getter, Consumer<String> setter) {
        this.value = null;
        this.getter = getter;
        this.setter = setter;
    }

    public void setValue(String value) {
        if (this.getter != null) {
            if (this.setter == null)
                return;

            this.setter.accept(value);
            return;
        }

        this.value = value;
    }

    public void setValue(Supplier<String> supplier, Consumer<String> setter) {
        this.getter = supplier;
        this.setter = setter;
        this.value = null;
    }

    public String getString() {
        if (this.getter == null)
            return this.value;
        return this.getter.get();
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
        return this.getter != null;
    }

    public boolean isStatic() {
        return this.getter == null;
    }
}
