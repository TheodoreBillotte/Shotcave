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

    public void setString(String variable, String value) {
        this.variables.put(variable, new VariableValue(value));
    }

    public void setString(String variable, Supplier<String> value) {
        this.variables.put(variable, new VariableValue(value));
    }

    public void setInt(String variable, Integer value) {
        setString(variable, String.valueOf(value));
    }
    
    public void setInt(String variable, Supplier<Integer> value) {
        setString(variable, () -> String.valueOf(value.get()));
    }

    public void setLong(String variable, Long value) {
        setString(variable, String.valueOf(value));
    }

    public void setLong(String variable, Supplier<Long> value) {
        setString(variable, () -> String.valueOf(value.get()));
    }
    
    public void setDouble(String variable, Double value) {
        setString(variable, String.valueOf(value));
    }
    
    public void setDouble(String variable, Supplier<Double> value) {
        setString(variable, () -> String.valueOf(value.get()));
    }
    
    public void setBoolean(String variable, Boolean value) {
        setString(variable, String.valueOf(value));
    }
    
    public void setBoolean(String variable, Supplier<Boolean> value) {
        setString(variable, () -> String.valueOf(value.get()));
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

