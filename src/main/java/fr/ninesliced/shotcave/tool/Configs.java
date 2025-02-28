package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.Shotcave;
import org.bukkit.configuration.file.YamlConfiguration;

import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Configs {

    private static final List<String> configsName = new ArrayList<>();
    private static final HashMap<String, File> configsFile = new HashMap<>();
    private static final HashMap<String, YamlConfiguration> configs = new HashMap<>();

    public static void load() {
        configsFile.clear();
        configs.clear();
        for (String config : configsName)
            loadConfig(config, true);
    }

    public static void loadConfig(String config, boolean exists) {
        if (configsFile.containsKey(config)) return;
        File file = new File(Shotcave.instance.getDataFolder() + "/" + config + ".yml");
        if (!file.exists() && !exists) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                LoggerUtil.warning("Configs.loadConfig: Can't create the config " + config + ": " + e);
                return;
            }
        }
        if (!file.isFile()) Shotcave.instance.saveResource(config + ".yml", exists);

        configsFile.put(config, file);
        configs.put(config, YamlConfiguration.loadConfiguration(file));
    }

    public static void register(String config) {
        configsName.add(config);
    }

    public static void register(List<String> configs) {
        configsName.addAll(configs);
    }

    public static void remove(String config) {
        configsName.remove(config);
    }

    @Nullable
    public static YamlConfiguration getConfig(String config) {
        YamlConfiguration yamlConfig = configs.get(config);
        if (yamlConfig == null) {
            LoggerUtil.warning("Configs.getConfig: Config file '" + config + "' doesn't exist or cannot be accessed.");
        }
        return yamlConfig;
    }

    public static File getFile(String config) {
        return configsFile.get(config);
    }

    public static void save(String config) {
        try {
            configs.get(config).save(configsFile.get(config));
        } catch (IOException e) {
            LoggerUtil.warning("Can't save the config " + config + ": " + e);
        }
    }

}
