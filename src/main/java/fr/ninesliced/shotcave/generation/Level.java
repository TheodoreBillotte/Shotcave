package fr.ninesliced.shotcave.generation;

import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.generation.ILevelFloor;
import fr.ninesliced.shotcave.api.generation.INaturalSpawn;
import fr.ninesliced.shotcave.api.generation.MazeInfo;
import fr.ninesliced.shotcave.api.generation.WallPattern;
import fr.ninesliced.shotcave.api.generation.generator.IDungeonGenerator;
import fr.ninesliced.shotcave.api.generation.rooms.IRoom;
import fr.ninesliced.shotcave.api.generation.rooms.RoomType;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.util.noise.PerlinNoiseGenerator;
import org.joml.Vector3i;

import java.util.*;

public class Level implements ILevel {
    private static final HashMap<String, Level> levels = new HashMap<>();

    private MazeInfo mazeInfo;
    private final IDungeonGenerator generator;
    private final String name;
    private final String worldNameId;
    private final List<IMobConfig> boss = new ArrayList<>();
    private final long worldTime;
    private final Material[] dungeonBlocks;
    @SuppressWarnings("unchecked")
    private final List<IRoom>[] rooms = new List[RoomType.values().length];
    private final WallPattern wallPattern;
    private final PerlinNoiseGenerator noiseGenerator;
    private final String worldLevelName;
    private final double endKillPercentage;
    private final boolean isBranchImportant;
    private final int mobSpawnProtection;
    private NaturalSpawn naturalSpawn;
    private final List<ILevelFloor> floors = new ArrayList<>();

    public Level(ConfigurationSection section) {
        this.name = section.getName();

        this.worldLevelName = section.getString("world-level-name", "");
        this.worldNameId = "world." + section.getString("world", "world");
        this.worldTime = (long) section.getDouble("world-time", 1000);
        this.wallPattern = WallPattern.valueOf(section.getString("wall-pattern", "PERLIN_NOISE").toUpperCase());
        this.endKillPercentage = section.getDouble("end-kill-percentage", 95);
        this.noiseGenerator = new PerlinNoiseGenerator(42);
        this.isBranchImportant = section.getBoolean("branch-important", false);
        final List<String> blockTypeList = section.getStringList("wall-blocks");
        this.mobSpawnProtection = section.getInt("mob-spawn-protection", 2);
        dungeonBlocks = new Material[blockTypeList.size()];

        if (section.contains("boss")) {
            if (section.isString("boss")) {
                IMobConfig bossMob = MobConfigManager.getInstance().getMobConfig(section.getString("boss", ""));
                if (bossMob != null)
                    this.boss.add(bossMob);
            } else if (section.isList("boss")) {
                for (String bossName : section.getStringList("boss")) {
                    IMobConfig bossMob = MobConfigManager.getInstance().getMobConfig(bossName);
                    if (bossMob == null) continue;
                    this.boss.add(bossMob);
                }
            }
        }

        loadFloors(section);

        for (int i = 0; i < blockTypeList.size(); i++)
            dungeonBlocks[i] = Material.getMaterial(blockTypeList.get(i));

        for (int i = 0; i < rooms.length; i++)
            rooms[i] = new ArrayList<>();

        this.generator = new DungeonGenerator(this, Objects.requireNonNull(section.getConfigurationSection("generation")));
        if (!section.contains("rooms")) return;

        for (String roomGroup : section.getStringList("rooms")) {
            Configs.loadConfig("rooms/" + roomGroup, true);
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

        this.naturalSpawn = new NaturalSpawn(this);
    }

    private void loadFloors(ConfigurationSection section) {
        if (section == null) return;
        if (!section.isConfigurationSection("floors")) {
            floors.add(new LevelFloor(section));
            return;
        }

        ConfigurationSection floorsSection = section.getConfigurationSection("floors");
        if (floorsSection == null)
            return;

        for (String key : floorsSection.getKeys(false)) {
            ConfigurationSection floorSection = floorsSection.getConfigurationSection(key);
            if (floorSection == null)
                continue;

            floors.add(new LevelFloor(floorSection));
        }
    }

    public static void load() {
        LoggerUtil.info("loading levels...");
        YamlConfiguration config = Configs.getConfig("levels");
        if (config == null) return;
        levels.clear();
        for (String levelName : config.getKeys(false)) {
            ConfigurationSection section = config.getConfigurationSection(levelName);
            if (section == null) continue;
            levels.put(levelName, new Level(section));
        }
        LoggerUtil.info("loaded " + levels.size() + " levels");
    }

    public Material getWallDungeonBlock(Vector3i globalPos, Vector3i relativePos, Random random) {
        GameMath math = new GameMath(random);
        switch (getWallPattern()) {
            case PERLIN_NOISE -> {
                double scale = 0.3;
                double scaleBig = 0.05;
                double r = noiseGenerator.noise(globalPos.x * scale, globalPos.y * scale, globalPos.z * scale);
                double rBig = noiseGenerator.noise(globalPos.x * scaleBig + 4269, globalPos.y * scaleBig + 4269, globalPos.z * scaleBig + 4269);
                r = math.clamp(r * 2.0f + rBig, -1.0f, 1.0f);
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

    public Material[] getDungeonBlocks() {
        return dungeonBlocks;
    }

    public List<IRoom>[] getRooms() {
        return rooms;
    }

    public List<IMobConfig> getBosses() {
        return boss;
    }

    public List<ILevelFloor> getFloors() {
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

    public String getWorldNameId() {
        return worldNameId;
    }
    public String getWorldName() {
        return Text.get(worldNameId);
    }

    public String getWorldLevelName() {
        return worldLevelName;
    }

    public double getEndKillPercentage() {
        return endKillPercentage;
    }

    public boolean isBranchImportant() {
        return isBranchImportant;
    }

    public int getMobSpawnProtection() {
        return mobSpawnProtection;
    }

    public MazeInfo getMazeInfo() {
        return mazeInfo;
    }

    public void setMazeInfo(MazeInfo mazeInfo) {
        this.mazeInfo = mazeInfo;
    }
}
