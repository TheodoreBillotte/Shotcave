package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3i;

public class Vector3fResult {
    private Vector3dResult rawValue;

    public Vector3fResult(ConfigurationSection section, String key, Vector3f defaultValue) {
        this.rawValue = new Vector3dResult(section, key, new Vector3d(defaultValue));
    }

    public Vector3f get(VariablesPackage variablesPackage) {
        return toVector3f(rawValue.get(variablesPackage));
    }

    private Vector3f toVector3f(Vector3d vector) {
        return new Vector3f((float) vector.x, (float) vector.y, (float) vector.z);
    }
}
