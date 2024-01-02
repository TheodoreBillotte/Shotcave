package fr.bytebroth.shotcave.config;

import fr.bytebroth.shotcave.tool.ConfigUtils;
import fr.bytebroth.shotcave.tool.Configs;
import fr.bytebroth.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

public class GameConfig {

    private static GameConfig instance = null;
    private String language;
    private Location lobby;
    private String resourcePack;

    public GameConfig() {
        YamlConfiguration config = Configs.getConfig("config");
        if (config == null) {
            LoggerUtil.warning("GeneralConfig: config file doesn't exist.");
            return;
        }

        this.language = config.getString("language", "en");
        this.lobby = ConfigUtils.getLocation(config.getConfigurationSection("lobby"));
        this.resourcePack = config.getString("resource-pack", "https://download.mc-packs.net/pack/0a27336fa12784ffd6fe00aea63fddc6903b7c7c.zip");
    }

    public String getLanguage() {
        return language;
    }

    public Location getLobby() {
        return lobby;
    }

    public String getResourcePack() {
        return resourcePack;
    }

    public static GameConfig getConfig() {
        if (instance == null)
            instance = new GameConfig();
        return instance;
    }
}
