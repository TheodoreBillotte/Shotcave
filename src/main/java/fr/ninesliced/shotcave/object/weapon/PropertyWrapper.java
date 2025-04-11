package fr.ninesliced.shotcave.object.weapon;

import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;

public class PropertyWrapper {
    private final HashMap<String, String> properties = new HashMap<>();

    public PropertyWrapper() {
    }
    
    public PropertyWrapper(ConfigurationSection section) {
        if (section == null)
            return;
        this.loadSection("", section);
    }

    private void loadSection(String parent, ConfigurationSection section) {
        for (String key : section.getKeys(false)) {
            String fullKey = parent.isEmpty() ? key : parent + "." + key;
            if (section.isString(key)) {
                properties.put(fullKey, section.getString(key));
            } else if (section.isInt(key)) {
                properties.put(fullKey, String.valueOf(section.getInt(key)));
            } else if (section.isDouble(key)) {
                properties.put(fullKey, String.valueOf(section.getDouble(key)));
            } else if (section.isBoolean(key)) {
                properties.put(fullKey, String.valueOf(section.getBoolean(key)));
            } else if (section.isList(key)) {
                properties.put(fullKey, section.getStringList(key).toString());
            } else if (section.isConfigurationSection(key)) {
                loadSection(fullKey, section.getConfigurationSection(key));
            }
        }
    }

    private void merge(ConfigurationSection section) {
        this.merge(section, false);
    }

    private void merge(ConfigurationSection section, boolean override) {
        this.merge(new PropertyWrapper(section), override);
    }

    private void merge(PropertyWrapper wrapper) {
        this.merge(wrapper, false);
    }

    private void merge(PropertyWrapper wrapper, boolean override) {
        for (String key : wrapper.properties.keySet()) {
            if (override || !properties.containsKey(key)) {
                properties.put(key, wrapper.properties.get(key));
            }
        }
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        PropertyWrapper clone = new PropertyWrapper();
        clone.properties.putAll(this.properties);
        return clone;
    }
}
