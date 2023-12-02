package fr.theobosse.shotcave.config;

import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

public class GameConfig {

    private static GameConfig instance = null;
    private String language;
    private Location lobby;

    public GameConfig() {
        YamlConfiguration config = Configs.getConfig("config");
        if (config == null) {
            LoggerUtil.warning("GeneralConfig: config file doesn't exist.");
            return;
        }

        this.language = config.getString("language", "en");
        this.lobby = ConfigUtils.getLocation(config.getConfigurationSection("lobby"));
    }

    public String getLanguage() {
        return language;
    }

    public Location getLobby() {
        return lobby;
    }

    public static GameConfig getConfig() {
        if (instance == null)
            instance = new GameConfig();
        return instance;
    }
}
