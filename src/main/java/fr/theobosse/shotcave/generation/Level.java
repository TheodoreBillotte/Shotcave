package fr.theobosse.shotcave.generation;

import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.generation.INaturalSpawn;
import fr.theobosse.shotcave.api.generation.WallPattern;
import fr.theobosse.shotcave.api.generation.generator.IDungeonGenerator;
import fr.theobosse.shotcave.api.generation.rooms.IRoom;
import fr.theobosse.shotcave.api.generation.rooms.RoomType;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.util.noise.PerlinNoiseGenerator;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class Level implements ILevel {

    private static final HashMap<String, Level> levels = new HashMap<>();


    private final IDungeonGenerator generator;
    private final String name;
    private final String worldNameId;
    private final IMobConfig boss;
    private final int dungeonRooms;
    private final int roomSize;
    private final int roomHeight;
    private final int branchSize;
    private final int branchSpawnChance;
    private final int branchRotationChance;
    private final int mainRotationChance;
    private final long worldTime;
    private final int mainWidth;
    private final int branchWidth;
    private final String generatorType;
    private final Material[] dungeonBlocks;
    private final List<IRoom>[] rooms = new List[RoomType.values().length];
    private final WallPattern wallPattern;
    private final int treasureSpawnChance;
    private final PerlinNoiseGenerator noiseGenerator;
    private final int floors;
    private final String worldLevelName;
    private NaturalSpawn naturalSpawn;

    public Level(ConfigurationSection section) {
        this.name = section.getName();

        this.worldLevelName = section.getString("world-level-name", "");
        this.worldNameId = "world." + section.getString("world", "world");
        this.dungeonRooms = section.getInt("dungeon-rooms", 100);
        this.roomSize = section.getInt("room-size", 4);
        this.roomHeight = section.getInt("room-height", 8);
        this.branchSpawnChance = section.getInt("branch-spawn-chance", 20);
        this.branchSize = section.getInt("branch-size", 4);
        this.mainRotationChance = section.getInt("main-rotation-chance", 25);
        this.branchRotationChance = section.getInt("branch-rotation-chance", 25);
        this.treasureSpawnChance = section.getInt("treasure-spawn-chance", 10);
        this.worldTime = (long) section.getDouble("world-time", 1000);
        this.mainWidth = section.getInt("main-width", 2);
        this.branchWidth = section.getInt("branch-width", 1);
        this.generatorType = section.getString("generator-type", "TRAVELER");
        this.boss = MobConfigManager.getConfigEntity(section.getString("boss", ""));
        this.wallPattern = WallPattern.valueOf(section.getString("wall-pattern", "PERLIN_NOISE"));
        this.noiseGenerator = new PerlinNoiseGenerator(42);
        this.floors = section.getInt("floors", 1);
        final List<String> blockTypeList = section.getStringList("wall-blocks");
        dungeonBlocks = new Material[blockTypeList.size()];

        for (int i = 0; i < blockTypeList.size(); i++)
            dungeonBlocks[i] = Material.getMaterial(blockTypeList.get(i));

        for (int i = 0; i < rooms.length; i++)
            rooms[i] = new ArrayList<>();

        this.generator = new DungeonGenerator(this);
        if (!section.contains("rooms")) return;

        for (String roomGroup : section.getStringList("rooms")) {
            Configs.loadConfig("rooms/" + roomGroup, false);
            ConfigurationSection groupConfig = Configs.getConfig("rooms/" + roomGroup);
            if (groupConfig == null) continue;
            for (String roomType : groupConfig.getKeys(false)) {
                ConfigurationSection roomTypeSection = groupConfig.getConfigurationSection(roomType);
                if (roomTypeSection == null) continue;
                for (String roomName : roomTypeSection.getKeys(false)) {
                    ConfigurationSection roomSection = roomTypeSection.getConfigurationSection(roomName);
                    if (roomSection == null) continue;
                    Room room = new Room(roomSection);
                    rooms[room.getType().ordinal()].add(room);
                }
            }
        }

        this.naturalSpawn = new NaturalSpawn(this, section);
    }

    public static void load() {
        YamlConfiguration config = Configs.getConfig("levels");
        if (config == null) return;
        levels.clear();
        for (String levelName : config.getKeys(false)) {
            ConfigurationSection section = config.getConfigurationSection(levelName);
            if (section == null) continue;
            levels.put(levelName, new Level(section));
        }
    }

    public Material getWallDungeonBlock(Vector3i globalPos, Vector3i relativePos, Random random) {
        switch (getWallPattern()) {
            case PERLIN_NOISE -> {
                double scale = 0.3;
                double scaleBig = 0.05;
                double r = noiseGenerator.noise(globalPos.x * scale, globalPos.y * scale, globalPos.z * scale);
                double rBig = noiseGenerator.noise(globalPos.x * scaleBig + 4269, globalPos.y * scaleBig + 4269, globalPos.z * scaleBig + 4269);
                r = GameMath.clamp(r * 2.0f + rBig, -1.0f, 1.0f);
                r = r / 2 + 0.5f;
                return getDungeonBlocks()[(int) Math.floor(r * getDungeonBlocks().length * 0.99)];
            }
            case LINEAR -> {
                return getDungeonBlocks()[Math.min(getDungeonBlocks().length - 1, relativePos.y)];
            }
            case STRIPES -> {
                return getDungeonBlocks()[relativePos.y % getDungeonBlocks().length];
            }
            default -> {
                return getDungeonBlocks()[random.nextInt(getDungeonBlocks().length)];
            }
        }
    }

    public Material getWallDungeonBlock(Location loc, Vector3i pos, Random random) {
        return getWallDungeonBlock(new Vector3i(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()), pos, random);
    }

    public static Level getLevel(String name) {
        return levels.get(name);
    }

    public IDungeonGenerator getGenerator() {
        return generator;
    }

    public String getName() {
        return name;
    }

    public INaturalSpawn getNaturalSpawn() {
        return naturalSpawn;
    }

    public int getMainRotationChance() {
        return mainRotationChance;
    }

    public int getDungeonRooms() {
        return dungeonRooms;
    }

    public int getBranchSpawnChance() {
        return branchSpawnChance;
    }

    public int getBranchRotationChance() {
        return branchRotationChance;
    }

    public int getTreasureSpawnChance() {
        return treasureSpawnChance;
    }

    public int getBranchSize() {
        return branchSize;
    }

    public int getRoomSize() {
        return roomSize;
    }

    public int getRoomHeight() {
        return roomHeight;
    }

    public Material[] getDungeonBlocks() {
        return dungeonBlocks;
    }

    public List<IRoom>[] getRooms() {
        return rooms;
    }

    public IMobConfig getBoss() {
        return boss;
    }

    public int getFloors() {
        return floors;
    }

    public long getWorldTime() {
        return worldTime;
    }

    public WallPattern getWallPattern() {
        return wallPattern;
    }

    public static HashMap<String, Level> getLevels() {
        return levels;
    }

    public int getBranchWidth() {
        return branchWidth;
    }

    public int getMainWidth() {
        return mainWidth;
    }

    public int getPathWidth(boolean isMain) {
        return isMain ? mainWidth : branchWidth;
    }

    public String getGeneratorType() {
        return generatorType;
    }

    public String getWorldNameId() {
        return worldNameId;
    }
    public String getWorldName() {
        return Text.get(worldNameId);
    }

    public String getWorldLevelName() {
        return worldLevelName;
    }

}
