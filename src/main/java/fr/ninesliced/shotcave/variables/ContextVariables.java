package fr.ninesliced.shotcave.variables;

import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.function.Consumer;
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

    public void setString(String variable, Supplier<String> value, Consumer<String> setter) {
        this.variables.put(variable, new VariableValue(value, setter));
    }

    public void setInt(String variable, Integer value) {
        setString(variable, String.valueOf(value));
    }
    
    public void setInt(String variable, Supplier<Integer> value, Consumer<Integer> setter) {
        setString(variable, () -> String.valueOf(value.get()), (v) -> setter.accept(Integer.parseInt(v)));
    }

    public void setLong(String variable, Long value) {
        setString(variable, String.valueOf(value));
    }

    public void setLong(String variable, Supplier<Long> value, Consumer<Long> setter) {
        setString(variable, () -> String.valueOf(value.get()), (v) -> setter.accept(Long.parseLong(v)));
    }
    
    public void setDouble(String variable, Double value) {
        setString(variable, String.valueOf(value));
    }
    
    public void setDouble(String variable, Supplier<Double> value, Consumer<Double> setter) {
        setString(variable, () -> String.valueOf(value.get()), (v) -> setter.accept(Double.parseDouble(v)));
    }
    
    public void setBoolean(String variable, Boolean value) {
        setString(variable, String.valueOf(value));
    }
    
    public void setBoolean(String variable, Supplier<Boolean> value, Consumer<Boolean> setter) {
        setString(variable, () -> String.valueOf(value.get()), (v) -> setter.accept(Boolean.parseBoolean(v)));
    }

    public void addProperties(PropertyWrapper wrapper) {
        wrapper.getProperties().forEach((key, value) ->
                setString(key, () -> value, (v) -> wrapper.setValue(key, v)));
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

