package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.manager.GameModuleManager;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2d;
import org.joml.Vector2i;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigUtils {

    public static Location getLocation(ConfigurationSection section) {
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

    public static Location getLocation(ConfigurationSection section, World world) {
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

    public static Vector getVector(ConfigurationSection section) {
        if (section == null)
            return new Vector(0, 0, 0);
        return new Vector(
                section.getDouble("x", 0),
                section.getDouble("y", 0),
                section.getDouble("z", 0)
        );
    }


    public static Color getColor(ConfigurationSection section) {
        if (section == null)
            return Color.BLACK;
        return Color.fromRGB(
                section.getInt("r", 0),
                section.getInt("g", 0),
                section.getInt("b", 0)
        );
    }

    public static Vector2i getRangeInt(ConfigurationSection section, String path) {
        return getRangeInt(section, path, 0);
    }

    public static Vector2i getRangeInt(ConfigurationSection section, String path, int defaultValue) {
        String[] range = section.getString(path, String.valueOf(defaultValue)).split("~");
        if (range.length == 1)
            return new Vector2i(Integer.parseInt(range[0]), Integer.parseInt(range[0]));
        return new Vector2i(Integer.parseInt(range[0]), Integer.parseInt(range[1]));
    }

    public static Vector2d getRangeDouble(ConfigurationSection section, String path, int defaultValue) {
        String[] range = section.getString(path, String.valueOf(defaultValue)).split("~");
        if (range.length == 1)
            return new Vector2d(Double.parseDouble(range[0]), Double.parseDouble(range[0]));
        return new Vector2d(Double.parseDouble(range[0]), Double.parseDouble(range[1]));
    }

    public static TrimMaterial getTrimMaterial(String trimMaterial) {
        return switch (trimMaterial.toUpperCase()) {
            case "AMETHYST" -> TrimMaterial.AMETHYST;
            case "COPPER" -> TrimMaterial.COPPER;
            case "DIAMOND" -> TrimMaterial.DIAMOND;
            case "EMERALD" -> TrimMaterial.EMERALD;
            case "GOLD" -> TrimMaterial.GOLD;
            case "IRON" -> TrimMaterial.IRON;
            case "LAPIS" -> TrimMaterial.LAPIS;
            case "NETHERITE" -> TrimMaterial.NETHERITE;
            case "REDSTONE" -> TrimMaterial.REDSTONE;
            default -> TrimMaterial.QUARTZ;
        };
    }

    public static TrimPattern getTrimPattern(String trimPattern) {
        return switch (trimPattern.toUpperCase()) {
            case "DUNE" -> TrimPattern.DUNE;
            case "EYE" -> TrimPattern.EYE;
            case "RIB" -> TrimPattern.RIB;
            case "SENTRY" -> TrimPattern.SENTRY;
            case "SNOUT" -> TrimPattern.SNOUT;
            case "SPIRE" -> TrimPattern.SPIRE;
            case "TIDE" -> TrimPattern.TIDE;
            case "VEX" -> TrimPattern.VEX;
            case "WARD" -> TrimPattern.WARD;
            case "WILD" -> TrimPattern.WILD;
            default -> TrimPattern.COAST;
        };
    }


    public static PotionEffect getPotionEffect(@Nullable ConfigurationSection config) {
        if (config == null)
            return null;

        String effectName = config.getString("type", "[null]");
        int maxSpawnDelay = config.getInt("delay", 20);
        int effectDuration = config.getInt("duration", 50);
        int effectAmplifier = config.getInt("amplifier", 1);
        boolean isEffectAmbient = config.getBoolean("ambient", false);
        boolean isEffectShowParticle = config.getBoolean("particles", false);

        PotionEffectType effectType = GameUtil.getPotionEffectType(effectName);
        if (effectType == null) {
            LoggerUtil.warning("GameUtil.newPotionEffect: no PotionEffectType found with name '" + effectName + "'.");
            return null;
        }

        return new PotionEffect(effectType, effectDuration, effectAmplifier, isEffectAmbient, isEffectShowParticle);
    }

    public static Vector3f getVector3f(ConfigurationSection section) {
        if (section == null)
            return new Vector3f();
        return new Vector3f(
                (float) section.getDouble("x", 0),
                (float) section.getDouble("y", 0),
                (float) section.getDouble("z", 0)
        );
    }

    public static Vector3d getVector3d(ConfigurationSection section) {
        if (section == null)
            return new Vector3d();
        return new Vector3d(
                section.getDouble("x", 0),
                section.getDouble("y", 0),
                section.getDouble("z", 0)
        );
    }

    public static List<GameAction> getGameActions(ConfigurationSection section, String path) {
        if (section == null)
            return new ArrayList<>();

        List<GameAction> actions = new ArrayList<>();

        if (section.isConfigurationSection(path)) {
            section = section.getConfigurationSection(path);
            if (section == null)
                return actions;
            
            for (String key : section.getKeys(false)) {
                ConfigurationSection moduleSection = section.getConfigurationSection(key);
                if (moduleSection == null)
                    moduleSection = section;

                GameAction module = GameModuleManager.getInstance().getModule(key, moduleSection);
                if (module == null)
                    continue;
                
                actions.add(module);
            }
        } else if (section.isList(path)) {
            Map<String, ConfigurationSection> sections = ConfigUtils.getConfigurationMap(section, path);
            for (Map.Entry<String, ConfigurationSection> entry : sections.entrySet()) {
                GameAction module = GameModuleManager.getInstance().getModule(entry.getKey(), entry.getValue());
                if (module == null)
                    continue;

                actions.add(module);
            }
        }

        return actions;
    }

    public static Map<String, ConfigurationSection> getConfigurationMap(ConfigurationSection section, String path) {
        if (section == null)
            return null;

        Map<String, ConfigurationSection> configs = new HashMap<>();
        List<Map<?, ?>> mapList = section.getMapList(path);

        for (Map<?,?> modEntry : mapList) {
            Map.Entry<?,?> e = modEntry.entrySet().iterator().next();
            String moduleName = e.getKey().toString();
            YamlConfiguration tmp = new YamlConfiguration();

            if (e.getValue() instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) e.getValue();

                tmp.createSection(moduleName, data);

                configs.put(moduleName, tmp.getConfigurationSection(moduleName));
            } else {
                tmp.set(moduleName, e.getValue());
                configs.put(moduleName, tmp);
            }
        }

        return configs;
    }
}
