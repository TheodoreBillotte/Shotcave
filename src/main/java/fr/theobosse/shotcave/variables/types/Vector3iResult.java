package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariableParser;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3i;

public class Vector3iResult {
    private IntResult rawValueX;
    private IntResult rawValueY;
    private IntResult rawValueZ;

    private final boolean cached;
    private final Vector3i cache;

    public Vector3iResult(ConfigurationSection section, String key, Vector3i defaultValue) {
        section = section.getConfigurationSection(key);
        if (section == null) {
            this.cached = true;
            this.cache = defaultValue;
            return;
        }

        this.cache = null;
        this.cached = false;

        this.rawValueX = new IntResult(section, "x", defaultValue.x);
        this.rawValueY = new IntResult(section, "y", defaultValue.y);
        this.rawValueZ = new IntResult(section, "z", defaultValue.z);
    }

    public Vector3i get(VariablesPackage variablesPackage) {
        if (cached)
            return cache;
        return new Vector3i(rawValueX.get(variablesPackage), rawValueY.get(variablesPackage), rawValueZ.get(variablesPackage));
    }
}
