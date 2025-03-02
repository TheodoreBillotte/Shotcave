package fr.ninesliced.shotcave.generation;

import fr.ninesliced.shotcave.api.generation.rooms.IRoom;
import fr.ninesliced.shotcave.api.generation.rooms.IRoomBlock;
import fr.ninesliced.shotcave.api.generation.rooms.RoomBlockData;
import fr.ninesliced.shotcave.api.generation.rooms.RoomType;
import fr.ninesliced.shotcave.manager.RoomBlockManager;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3f;
import org.joml.Vector3i;

import java.util.HashMap;

public class Room implements IRoom {

    private final String name;
    private final int weight;
    private final HashMap<Vector3i, RoomBlockData> blocks;
    private final Vector3f size;
    private RoomType type;

    public Room(ConfigurationSection section) {
        this.blocks = new HashMap<>();
        this.name = section.getName();
        this.weight = section.getInt("weight", 100);
        this.size = section.contains("size") ? ConfigUtils.getVector3f(section.getConfigurationSection("size")) : null;

        ConfigurationSection parent = section.getParent();
        if (parent == null) return;
        this.type = RoomType.valueOf(parent.getName().toUpperCase());

        for (String vector : section.getKeys(false)) {
            if (vector.equals("weight") || vector.equals("size")) continue;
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
            blocks.put(new Vector3i(x, y, z), new RoomBlockData(RoomBlockManager.getInstance().get(split[0]), split[1]));
        }
    }

    public Room(Vector3i size, String groupName, String name, Location loc, RoomType type) {
        this.name = name;
        this.type = type;
        this.blocks = new HashMap<>();
        this.size = new Vector3f(size);
        this.weight = 1;
        String configPath = "rooms/" + groupName;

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

        section.set("size.x", size.x);
        section.set("size.y", size.y);
        section.set("size.z", size.z);

        for (int ix = 0; ix < size.x; ix++) {
            vector.x = ix;
            for (int iy = 0; iy < size.y; iy++) {
                vector.y = iy;
                for (int iz = 0; iz < size.z; iz++) {
                    vector.z = iz;

                    Block block = world.getBlockAt(loc.getBlockX() + ix, loc.getBlockY() + iy, loc.getBlockZ() + iz);
                    BlockData blockData = block.getBlockData();
                    if (blockData.getMaterial().equals(Material.AIR)) continue;

                    IRoomBlock roomBlock = RoomBlockManager.getInstance().get(block);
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

    public Vector3f getSize() {
        return size;
    }
}
