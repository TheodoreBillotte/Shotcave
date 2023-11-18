package fr.theobosse.shotcave.config;

import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.file.YamlConfiguration;

public class GameConfig {

    private static GameConfig instance;

    private String language;

    public GameConfig() {
        YamlConfiguration config = Configs.getConfig("config");
        if (config == null) {
            LoggerUtil.warning("GeneralConfig: config file doesn't exist.");
            return;
        }

        this.language = config.getString("language", "en");
    }

    public String getLanguage() {
        return language;
    }

    public static GameConfig getConfig() {
        if (instance == null)
            instance = new GameConfig();
        return instance;
    }
}
