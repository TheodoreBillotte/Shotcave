package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class RangeResult {
    private final StringResult rawValue;

    public RangeResult(ConfigurationSection section, String key, Vector2i defaultValue) {
        this.rawValue = new StringResult(section, key, defaultValue.x + "~" + defaultValue.y);
    }

    public Vector2i get(VariablesPackage variablesPackage) {
        String[] parts = this.rawValue.get(variablesPackage).split("~");
        int min = Integer.parseInt(parts[0]);
        int max;
        if (parts.length == 1) {
            max = min;
        } else {
            max = Integer.parseInt(parts[1]);
        }

        return new Vector2i(min, max);
    }

    public int getRandom(VariablesPackage variablesPackage) {
        Vector2i range = get(variablesPackage);
        return (int) (Math.random() * (range.y - range.x + 1)) + range.x;
    }
}
