package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.util.Vector;

public class VectorResult {
    private DoubleResult rawValueX;
    private DoubleResult rawValueY;
    private DoubleResult rawValueZ;

    private final boolean cached;
    private final Vector cache;

    public VectorResult(ConfigurationSection section, String key, Vector defaultValue) {
        section = section.getConfigurationSection(key);
        if (section == null) {
            this.cached = true;
            this.cache = defaultValue;
            return;
        }

        this.cache = null;
        this.cached = false;

        this.rawValueX = new DoubleResult(section, "x", defaultValue.getX());
        this.rawValueY = new DoubleResult(section, "y", defaultValue.getY());
        this.rawValueZ = new DoubleResult(section, "z", defaultValue.getZ());
    }

    public Vector get(VariablesPackage variablesPackage) {
        if (cached)
            return cache;
        return new Vector(rawValueX.get(variablesPackage), rawValueY.get(variablesPackage), rawValueZ.get(variablesPackage));
    }
}
