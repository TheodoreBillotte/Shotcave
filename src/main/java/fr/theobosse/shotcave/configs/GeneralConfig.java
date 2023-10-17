package fr.theobosse.shotcave.configs;

import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.file.YamlConfiguration;

public class GeneralConfig {

    private static GeneralConfig instance;

    private String language;

    public GeneralConfig() {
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

    public static GeneralConfig getConfig() {
        if (instance == null)
            instance = new GeneralConfig();
        return instance;
    }
}
