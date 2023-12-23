package fr.theobosse.shotcave.variables;

import fr.theobosse.shotcave.variables.types.BooleanResult;
import fr.theobosse.shotcave.variables.types.DoubleResult;
import fr.theobosse.shotcave.variables.types.IntResult;
import fr.theobosse.shotcave.variables.types.StringResult;
import org.bukkit.configuration.ConfigurationSection;

public class ConfigurationContext {

    private final ConfigurationSection section;

    public ConfigurationContext(ConfigurationSection section) {
        this.section = section;
    }

    public boolean contains(String key) {
        return section.contains(key);
    }

    public IntResult getInt(String key) {
        return new IntResult(section.getString(key));
    }

    public IntResult getInt(String key, int defaultValue) {
        return new IntResult(section.getString(key, String.valueOf(defaultValue)));
    }

    public DoubleResult getDouble(String key) {
        return new DoubleResult(section.getString(key));
    }

    public DoubleResult getDouble(String key, double defaultValue) {
        return new DoubleResult(section.getString(key, String.valueOf(defaultValue)));
    }

    public StringResult getString(String key) {
        return new StringResult(section.getString(key));
    }

    public StringResult getString(String key, String defaultValue) {
        return new StringResult(section.getString(key, defaultValue));
    }

    public BooleanResult getBoolean(String key) {
        return new BooleanResult(section.getString(key));
    }

    public BooleanResult getBoolean(String key, boolean defaultValue) {
        return new BooleanResult(section.getString(key, String.valueOf(defaultValue)));
    }

    public ConfigurationSection getConfigurationSection() {
        return section;
    }
}
