package fr.ninesliced.shotcave.config;

import fr.ninesliced.shotcave.game.GameStructure;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

public class PluginConfig {

    private static PluginConfig instance = null;
    private int utc;
    private String language;
    private Location lobby;
    private boolean resourcePackEnabled;
    private boolean clearDungeonOnEnd;
    private String resourcePackURL;
    private String defaultGameStructureName;
    private GameStructure defaultGameStructure = null;

    private PluginConfig() {
        YamlConfiguration config = Configs.getConfig("config");
        if (config == null) {
            LoggerUtil.warning("PluginConfig.<init>: config file doesn't exist.");
            return;
        }

        this.language = config.getString("language", "en");
        this.lobby = ConfigUtils.getLocation(config.getConfigurationSection("lobby"));
        this.resourcePackEnabled = config.getBoolean("resource-pack-enabled", true);
        this.resourcePackURL = config.getString("resource-pack-url", "https://github.com/Bytebroth/ShotcaveResourcePack/raw/main/roguelike_pack.zip");
        this.utc = config.getInt("utc", 2);

        this.defaultGameStructureName = config.getString("default-game-structure", "normal");
        this.clearDungeonOnEnd = config.getBoolean("clear-dungeon", true);
    }

    public static PluginConfig getConfig() {
        if (instance == null)
            instance = new PluginConfig();
        return instance;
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

    public boolean clearDungeonOnEnd() {
        return clearDungeonOnEnd;
    }

    public String getDefaultGameStructureName() {
        return defaultGameStructureName;
    }

    public GameStructure getDefaultGameStructure() {
        if (defaultGameStructure != null)
            return defaultGameStructure;

        GameStructure structure = GameStructure.getStructure(defaultGameStructureName);
        this.defaultGameStructure = structure;
        return structure;
    }

    public int getUtc() {
        return utc;
    }
}
