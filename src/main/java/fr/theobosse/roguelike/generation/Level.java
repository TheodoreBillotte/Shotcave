package fr.theobosse.roguelike.generation;

import fr.theobosse.roguelike.tools.Configs;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Level {

    private static final HashMap<String, Level> levels = new HashMap<>();


    private final DungeonGenerator generator;
    private final String name;
    private NaturalSpawn naturalSpawn;

    public Level(ConfigurationSection section) {
        this.name = section.getName();
        final int dungeonRooms = section.getInt("dungeon-rooms", 100);
        final int gridSize = section.getInt("grid-size", 20);
        final int roomSize = section.getInt("room-size", 4);
        final int roomHeight = section.getInt("room-height", 8);
        final int branchSpawnChance = section.getInt("branch-spawn-chance", 20);
        final int branchSize = section.getInt("branch-size", 4);
        final int mainRotationChance = section.getInt("main-rotation-chance", 25);
        final List<String> blockTypeList = section.getStringList("wall-blocks");
        final Material[] wallBlocks = new Material[blockTypeList.size()];

        for (int i = 0; i < blockTypeList.size(); i++)
            wallBlocks[i] = Material.getMaterial(blockTypeList.get(i));

        this.generator = new DungeonGenerator(dungeonRooms, gridSize, roomSize, roomHeight, branchSpawnChance,
                                                branchSize, mainRotationChance, wallBlocks, this);

        if (!section.contains("rooms")) return;
        ConfigurationSection roomsSection = section.getConfigurationSection("rooms");
        if (roomsSection == null) return;

        for (String roomName : roomsSection.getKeys(false)) {
            ConfigurationSection roomSection = roomsSection.getConfigurationSection(roomName);
            if (roomSection == null) continue;
            Room room = new Room(roomSection);
            generator.getRooms()[room.getType().id].add(room);
        }

        this.naturalSpawn = new NaturalSpawn(this, section);
    }

    public static void load() {
        YamlConfiguration config = Configs.getConfig("levels");
        for (String levelName : config.getKeys(false)) {
            ConfigurationSection section = config.getConfigurationSection(levelName);
            if (section == null) continue;
            levels.put(levelName, new Level(section));
        }
    }

    public static Level getLevel(String name) {
        return levels.get(name);
    }

    public DungeonGenerator getGenerator() {
        return generator;
    }

    public String getName() {
        return name;
    }

    public NaturalSpawn getNaturalSpawn() {
        return naturalSpawn;
    }

    public static HashMap<String, Level> getLevels() {
        return levels;
    }
}
