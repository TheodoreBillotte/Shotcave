package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariableParser;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

public class MaterialResult {
    private final String rawValue;
    private final Material cache;
    private final boolean cached;

    public MaterialResult(ConfigurationSection section, String key, Material defaultValue) {
        if (!section.contains(key)) {
            this.cache = defaultValue;
            this.cached = true;
            this.rawValue = null;
            return;
        }

        this.rawValue = section.getString(key);
        if (rawValue == null) {
            this.cache = defaultValue;
            this.cached = true;
            return;
        }

        Material cache;
        boolean cached;

        if (VariableParser.isStatic(rawValue)) {
            cache = Material.matchMaterial(rawValue);
            cached = true;
        } else {
            cache = Material.AIR;
            cached = false;
        }

        if (cache == null) {
            cache = Material.AIR;
        }

        this.cache = cache;
        this.cached = cached;
    }

    public Material get(VariablesPackage variablesPackage) {
        if (cached)
            return cache;
        Material material = Material.matchMaterial(VariableParser.parse(rawValue, variablesPackage));
        if (material == null)
            material = Material.AIR;
        return material;
    }
}
