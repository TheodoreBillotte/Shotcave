package fr.theobosse.roguelike.tools;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class ConfigUtils {

    public static Location getLocation(ConfigurationSection section)  {
        if (section == null)
            return new Location(Bukkit.getWorld("world"), 0, 100, 0, 0, 0);
        return new Location(
                Bukkit.getWorld(section.getString("world", "world")),
                section.getDouble("x", 0),
                section.getDouble("y", 100),
                section.getDouble("z", 0),
                (float) section.getDouble("yaw", 0),
                (float) section.getDouble("pitch", 0)
        );
    }

    public static Location getLocation(ConfigurationSection section, World world)  {
        if (section == null)
            return new Location(world, 0, 100, 0, 0, 0);
        return new Location(
                world,
                section.getDouble("x", 0),
                section.getDouble("y", 100),
                section.getDouble("z", 0),
                (float) section.getDouble("yaw", 0),
                (float) section.getDouble("pitch", 0)
        );
    }

    public static Vector2i getRange(ConfigurationSection section, String path) {
        String[] range = section.getString(path, "0").split("~");
        if (range.length == 1)
            return new Vector2i(Integer.parseInt(range[0]), Integer.parseInt(range[0]));
        return new Vector2i(Integer.parseInt(range[0]), Integer.parseInt(range[1]));
    }
}
