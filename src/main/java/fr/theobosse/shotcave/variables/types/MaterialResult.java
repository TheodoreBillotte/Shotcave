package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariableParser;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

public class MaterialResult {
    private final StringResult rawValue;
    private final Material cache;

    public MaterialResult(ConfigurationSection section, String key, Material defaultValue) {
        this.rawValue = new StringResult(section, key, null);
        this.cache = defaultValue;
    }

    public Material get(VariablesPackage variablesPackage) {
        String result = this.rawValue.get(variablesPackage);
        if (result == null)
            return this.cache;
        Material material = Material.matchMaterial(result);
        if (material == null)
            material = this.cache;
        return material;
    }
}
