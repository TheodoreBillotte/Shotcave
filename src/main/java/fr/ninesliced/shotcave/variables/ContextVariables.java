package fr.ninesliced.shotcave.variables;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.function.Supplier;

public class ContextVariables {

    private final HashMap<String, VariableValue> variables = new HashMap<>();

    @Nullable
    public VariableValue getValue(String variable) {
        if (!contains(variable))
            return null;
        return this.variables.get(variable);
    }

    public void setValue(String variable, String value) {
        this.variables.put(variable, new VariableValue(value));
    }

    public void setValue(String variable, Supplier<String> value) {
        this.variables.put(variable, new VariableValue(value));
    }

    public boolean contains(String variable) {
        return this.variables.containsKey(variable);
    }

    @Override
    public ContextVariables clone() {
        ContextVariables contextVariables = new ContextVariables();
        contextVariables.variables.putAll(this.variables);
        return contextVariables;
    }
}

