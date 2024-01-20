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
    private boolean resourcePackEnabled;
    private String resourcePackURL;

    public GameConfig() {
        YamlConfiguration config = Configs.getConfig("config");
        if (config == null) {
            LoggerUtil.warning("GeneralConfig: config file doesn't exist.");
            return;
        }

        this.language = config.getString("language", "en");
        this.lobby = ConfigUtils.getLocation(config.getConfigurationSection("lobby"));
        this.resourcePackEnabled = config.getBoolean("resource-pack-enabled", true);
        this.resourcePackURL = config.getString("resource-pack-url", "https://github.com/Bytebroth/ShotcaveResourcePack/raw/main/roguelike_pack.zip");
    }

    public String getLanguage() {
        return language;
    }

    public Location getLobby() {
        return lobby;
    }

    public boolean isResourcePackEnabled() {
        return resourcePackEnabled;
    }
    public String getResourcePackURL() {
        return resourcePackURL;
    }

    public static GameConfig getConfig() {
        if (instance == null)
            instance = new GameConfig();
        return instance;
    }

}
