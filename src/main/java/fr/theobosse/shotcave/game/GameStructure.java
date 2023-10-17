package fr.theobosse.shotcave.game;

import fr.theobosse.shotcave.api.game.IGameDifficulty;
import fr.theobosse.shotcave.api.game.IGameEquipment;
import fr.theobosse.shotcave.api.game.IGameStructure;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.generation.Level;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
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
    private final IGameDifficulty difficulty;
    private final IGameEquipment equipments;
    private final String name;
    @NotNull
    private final World world;
    private final Location lobby;
    private final int dungeonSize;
    private final double endKillPercentage;
    private final int dungeonHeight;
    private final int mobSpawnProtection;
    private final int maxWeapons;

    public GameStructure(ConfigurationSection section) {
        this.name = section.getName();
        this.levels = new ArrayList<>();
        this.canRegen = section.getBoolean("regeneration", false);
        this.friendlyFire = section.getBoolean("friendly-fire", false);
        this.dungeonSize = section.getInt("dungeon-size", 200);
        this.endKillPercentage = section.getDouble("end-kill-percentage", 95);
        this.dungeonHeight = section.getInt("dungeon-height", 120);
        this.mobSpawnProtection = section.getInt("mob-spawn-protection", 2);
        this.maxWeapons = section.getInt("max-weapons", 3);

        this.difficulty = new GameDifficulty(section.getConfigurationSection("difficulty"));
        this.equipments = new GameEquipment(this, section.getConfigurationSection("equipment"));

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
        this.lobby = ConfigUtils.getLocation(section.getConfigurationSection("lobby"));

        for (String levelName : section.getStringList("levels"))
            levels.add(Level.getLevel(levelName));
    }

    public static void load() {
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
    }

    public static void addStructure(GameStructure structure) {
        structures.put(structure.name, structure);
    }

    public static GameStructure getStructure(String name) {
        return structures.get(name);
    }

    public ArrayList<ILevel> getLevels() {
        return levels;
    }

    public IGameDifficulty getDifficulty() {
        return difficulty;
    }

    public IGameEquipment getEquipments() {
        return equipments;
    }

    public String getName() {
        return name;
    }

    public boolean canRegen() {
        return canRegen;
    }

    public @NotNull World getWorld() {
        return world;
    }

    public Location getLobby() {
        return lobby;
    }

    public int getDungeonSize() {
        return dungeonSize;
    }

    public double getEndKillPercentage() {
        return endKillPercentage;
    }

    public boolean isFriendlyFire() {
        return friendlyFire;
    }

    public int getDungeonHeight() {
        return dungeonHeight;
    }

    public int getMobSpawnProtection() {
        return mobSpawnProtection;
    }

    public int getMaxWeapons() {
        return maxWeapons;
    }

}
