package fr.theobosse.shotcave.generation;

import fr.theobosse.shotcave.api.generation.generator.IDungeonGenerator;
import fr.theobosse.shotcave.api.generation.rooms.IRoom;
import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import fr.theobosse.shotcave.api.generation.rooms.RoomBlockData;
import fr.theobosse.shotcave.api.generation.rooms.RoomType;
import fr.theobosse.shotcave.manager.RoomBlockManager;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3i;

import java.util.HashMap;

public class Room implements IRoom {

    private final String name;
    private final int weight;
    private final HashMap<Vector3i, RoomBlockData> blocks;
    private RoomType type;

    public Room(ConfigurationSection section) {
        this.blocks = new HashMap<>();
        this.name = section.getName();
        this.weight = section.getInt("weight", 100);

        ConfigurationSection parent = section.getParent();
        if (parent == null) return;
        this.type = RoomType.valueOf(parent.getName().toUpperCase());

        for (String vector : section.getKeys(false)) {
            if (vector.equals("weight")) continue;
            String[] coords = vector.split(",");
            int x, y, z;

            try {
                x = Integer.parseInt(coords[0]);
                y = Integer.parseInt(coords[1]);
                z = Integer.parseInt(coords[2]);
            } catch (NumberFormatException e) {
                LoggerUtil.warning("Room.<init>: Invalid vector in room " + name + " of type " + type.name() + ": " + vector);
                continue;
            }

            String data = section.getString(vector);
            if (data == null) {
                LoggerUtil.warning("Room.<init>: Invalid vector to load data in room " + name + " of type " + type.name());
                continue;
            }

            String[] split = data.split(":");
            blocks.put(new Vector3i(x, y, z), new RoomBlockData(RoomBlockManager.getStatic(split[0]), split[1]));
        }
    }

    public Room(Level level, String groupName, String name, Location loc, RoomType type) {
        this.name = name;
        this.type = type;
        this.blocks = new HashMap<>();
        this.weight = 1;
        String configPath = "rooms/" + groupName;
        IDungeonGenerator generator = level.getGenerator();

        World world = loc.getWorld();
        if (world == null) return;

        Configs.loadConfig(configPath, false);
        ConfigurationSection section = Configs.getConfig(configPath);
        if (section == null) {
            LoggerUtil.warning("Room.<init>: Unable to load levels config");
            return;
        }

        if (!section.contains(type.name()))
            section.createSection(type.name());
        section = section.getConfigurationSection(type.name());
        if (section == null) return;

        if (section.contains(name))
            section.set(name, null);
        section = section.createSection(name);
        Vector3i vector = new Vector3i();

        int roomHeight = generator.getRoomHeight();
        int roomSize = generator.getRoomSize();
        if (type == RoomType.BOSS_CLOSED || type == RoomType.BOSS_OPEN)
            roomSize *= generator.getBossRoomSize();

        for (int ix = 0; ix < roomSize; ix++) {
            vector.x = ix;
            for (int iy = 0; iy < roomHeight; iy++) {
                vector.y = iy;
                for (int iz = 0; iz < roomSize; iz++) {
                    vector.z = iz;

                    Block block = world.getBlockAt(loc.getBlockX() + ix, loc.getBlockY() + iy, loc.getBlockZ() + iz);
                    BlockData blockData = block.getBlockData();
                    if (blockData.getMaterial().equals(Material.AIR)) continue;

                    IRoomBlock roomBlock = RoomBlockManager.getStatic(block);
                    RoomBlockData roomBlockData = new RoomBlockData(roomBlock, roomBlock.getData(block));
                    blocks.put(vector, roomBlockData);
                    section.set(vector.x + "," + vector.y + "," + vector.z, roomBlock.getNamespace() + ":" + roomBlockData.data());
                }
            }
        }
        Configs.save(configPath);
    }

    public String getName() {
        return name;
    }

    public RoomType getType() {
        return type;
    }

    public HashMap<Vector3i, RoomBlockData> getBlocks() {
        return blocks;
    }

    public int getWeight() {
        return weight;
    }

}
