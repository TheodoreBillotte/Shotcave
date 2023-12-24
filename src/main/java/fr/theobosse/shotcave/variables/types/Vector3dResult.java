package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3d;
import org.joml.Vector3i;

public class Vector3dResult {
    private DoubleResult rawValueX;
    private DoubleResult rawValueY;
    private DoubleResult rawValueZ;

    private final boolean cached;
    private final Vector3d cache;

    public Vector3dResult(ConfigurationSection section, String key, Vector3d defaultValue) {
        section = section.getConfigurationSection(key);
        if (section == null) {
            this.cached = true;
            this.cache = defaultValue;
            return;
        }

        this.cache = null;
        this.cached = false;

        this.rawValueX = new DoubleResult(section, "x", defaultValue.x);
        this.rawValueY = new DoubleResult(section, "y", defaultValue.y);
        this.rawValueZ = new DoubleResult(section, "z", defaultValue.z);
    }

    public Vector3d get(VariablesPackage variablesPackage) {
        if (cached)
            return cache;
        return new Vector3d(rawValueX.get(variablesPackage), rawValueY.get(variablesPackage), rawValueZ.get(variablesPackage));
    }
}
