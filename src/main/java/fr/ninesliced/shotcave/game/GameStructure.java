package fr.ninesliced.shotcave.game;

import fr.ninesliced.shotcave.api.game.IGameEquipment;
import fr.ninesliced.shotcave.api.game.IGameStructure;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.generation.Level;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;

public class GameStructure implements IGameStructure {

    private static final HashMap<String, GameStructure> structures = new HashMap<>();
    private final ArrayList<ILevel> levels;
    private final boolean canRegen;
    private final boolean friendlyFire;
    private final IGameEquipment equipments;
    private final String name;
    @NotNull
    private final World world;
    private final int dungeonSize;
    private final int dungeonHeight;
    private final int maxWeapons;
    private final boolean hasPlayerGlowing;
    private final Lobby lobby;
    private final int minPlayers;
    private final int maxPlayers;
    private final GameMode gameMode;

    public GameStructure(ConfigurationSection section) {
        this.name = section.getName();
        this.levels = new ArrayList<>();
        this.canRegen = section.getBoolean("regeneration", false);
        this.friendlyFire = section.getBoolean("friendly-fire", false);
        this.dungeonSize = section.getInt("dungeon-size", 200);
        this.dungeonHeight = section.getInt("dungeon-height", 120);
        this.maxWeapons = section.getInt("max-weapons", 3);
        this.hasPlayerGlowing = section.getBoolean("glowing", true);
        this.minPlayers = section.getInt("min-players", 1);
        this.maxPlayers = section.getInt("max-players", 4);
        this.gameMode = GameMode.valueOf(section.getString("gamemode", "ADVENTURE").toUpperCase());

        this.equipments = new GameEquipment(this, section.getConfigurationSection("equipment"));
        this.lobby = new Lobby(section.getConfigurationSection("lobby"));

        String worldName = section.getString("world");
        World levelWorld;
        if (worldName == null)
            levelWorld = Bukkit.getWorlds().get(0);
        else
            levelWorld = Bukkit.getWorld(worldName);

        if (levelWorld == null) {
            LoggerUtil.warning("GameStructure.<init>: cannot find world '" + worldName + "'");
            levelWorld = Bukkit.getWorlds().get(0);
        }
        this.world = levelWorld;
        for (String levelName : section.getStringList("levels"))
            levels.add(Level.getLevel(levelName));
    }

    public static void load() {
        LoggerUtil.info("loading game structures...");
        YamlConfiguration gameConfig = Configs.getConfig("games");
        if (gameConfig == null) {
            LoggerUtil.warning("GameStructure.load: Unable to load game config");
            return;
        }
        structures.clear();
        for (String game : gameConfig.getKeys(false)) {
            ConfigurationSection gameSection = gameConfig.getConfigurationSection(game);
            if (gameSection == null) continue;
            addStructure(new GameStructure(gameSection));
        }
        LoggerUtil.info("loaded " + structures.size() + " game structures");
    }

    public static void addStructure(GameStructure structure) {
        structures.put(structure.name, structure);
    }

    public static GameStructure getStructure(String name) {
        if (structures.isEmpty()) {
            LoggerUtil.warning("PluginConfig.getDefaultGameStructure: no game structure was found. Please define one in games.yml (make sure that default-game-structure is defined in config.yml)");
            return null;
        } else if (!structures.containsKey(name)) {
            LoggerUtil.warning("PluginConfig.getDefaultGameStructure: the game structure '" + name + "' was not found. Please make sure it is defined in games.yml");
            return structures.values().stream().toList().get(0);
        } else {
            return structures.get(name);
        }
    }

    @Override
    public ArrayList<ILevel> getLevels() {
        return levels;
    }

    @Override
    public IGameEquipment getEquipments() {
        return equipments;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean canRegen() {
        return canRegen;
    }

    @Override
    public @NotNull World getWorld() {
        return world;
    }

    @Override
    public Lobby getLobby() {
        return lobby;
    }

    @Override
    public int getDungeonSize() {
        return dungeonSize;
    }

    @Override
    public boolean isFriendlyFire() {
        return friendlyFire;
    }

    @Override
    public int getDungeonHeight() {
        return dungeonHeight;
    }

    @Override
    public int getMaxWeapons() {
        return maxWeapons;
    }

    @Override
    public int getMaxPlayers() {
        return maxPlayers;
    }

    @Override
    public int getMinPlayers() {
        return minPlayers;
    }

    @Override
    public boolean hasPlayerGlowing() {
        return hasPlayerGlowing;
    }

    @Override
    public GameMode getGameMode() {
        return gameMode;
    }

    public static HashMap<String, GameStructure> getStructures() {
        return structures;
    }

    @Override
    public int getKeySlot() {
        return maxWeapons;
    }
}
