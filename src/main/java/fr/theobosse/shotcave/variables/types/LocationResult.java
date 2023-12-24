package fr.theobosse.shotcave.variables.types;

import com.google.errorprone.annotations.Var;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public class LocationResult {

    private final Location defaultValue;
    private final boolean cached;
    private StringResult rawWorld;
    private DoubleResult rawX;
    private DoubleResult rawY;
    private DoubleResult rawZ;
    private DoubleResult rawYaw;
    private DoubleResult rawPitch;

    public LocationResult(ConfigurationSection section, String key, Location defaultValue) {
        this.defaultValue = defaultValue;
        section = section.getConfigurationSection(key);
        if (section == null) {
            this.cached = true;
            return;
        }

        this.cached = false;

        World world = defaultValue.getWorld();
        this.rawWorld = new StringResult(section, "world", world == null ? null : world.getName());
        this.rawX = new DoubleResult(section, "x", defaultValue.getX());
        this.rawY = new DoubleResult(section, "y", defaultValue.getY());
        this.rawZ = new DoubleResult(section, "z", defaultValue.getZ());
        this.rawYaw = new DoubleResult(section, "yaw", defaultValue.getYaw());
        this.rawPitch = new DoubleResult(section, "pitch", defaultValue.getPitch());
    }

    public Location get(VariablesPackage variablesPackage) {
        if (cached)
            return defaultValue;
        return new Location(Bukkit.getWorld(rawWorld.get(variablesPackage)),
                rawX.get(variablesPackage), rawY.get(variablesPackage), rawZ.get(variablesPackage),
                (float) rawYaw.get(variablesPackage), (float) rawPitch.get(variablesPackage));
    }
}
