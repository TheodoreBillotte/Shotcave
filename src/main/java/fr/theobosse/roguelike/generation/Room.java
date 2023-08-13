package fr.theobosse.roguelike.generation;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.generation.roomblocks.RoomBlock;
import fr.theobosse.roguelike.generation.roomblocks.RoomBlocks;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Debug;
import org.joml.Vector3i;

import java.util.HashMap;

public class Room {

    private final String name;
    private final int weight;
    private final HashMap<Vector3i, RoomBlockData> blocks;
    private RoomType type;

    public Room(ConfigurationSection section) {
        this.blocks = new HashMap<>();
        this.name = section.getName();
        this.weight = section.getInt("weight", 1);

        ConfigurationSection parent = section.getParent();
        if (parent == null) return;
        this.type = RoomType.valueOf(parent.getName().toUpperCase());
        ConfigurationSection blocksSection = section.getConfigurationSection("blocks");
        if (blocksSection == null) return;

        for (String vector : blocksSection.getKeys(false)) {
            String[] coords = vector.split(",");
            int x, y, z;

            try {
                x = Integer.parseInt(coords[0]);
                y = Integer.parseInt(coords[1]);
                z = Integer.parseInt(coords[2]);
            } catch (NumberFormatException e) {
                DebugUtil.warning("Room.<init>: Invalid vector in room " + name + " of type " + type.name() + ": " + vector);
                continue;
            }

            String data = blocksSection.getString(vector);
            if (data == null) {
                DebugUtil.warning("Room.<init>: Invalid vector to load data in room " + name + " of type " + type.name());
                continue;
            }

            String[] split = data.split(":");
            blocks.put(new Vector3i(x, y, z), new RoomBlockData(RoomBlocks.get(split[0]), split[1]));
        }
    }

    public Room(Level level, String name, Location loc, RoomType type) {
        this.name = name;
        this.type = type;
        this.blocks = new HashMap<>();
        this.weight = 1;

        World world = loc.getWorld();
        if (world == null) return;

        YamlConfiguration levels = Configs.getConfig("levels");
        if (levels == null) {
            DebugUtil.warning("Room.<init>: Unable to load levels config");
            return;
        }
        ConfigurationSection section = levels.getConfigurationSection(level.getName());
        if (section == null) return;

        if (!section.contains("rooms"))
            section.createSection("rooms");
        section = section.getConfigurationSection("rooms");
        if (section == null) return;

        if (!section.contains(type.name()))
            section.createSection(type.name());
        section = section.getConfigurationSection(type.name());
        if (section == null) return;

        if (!section.contains(name))
            section.createSection(name);
        section = section.getConfigurationSection(name);
        if (section == null) return;
        section.createSection("blocks");

        ConfigurationSection blockSection = section.getConfigurationSection("blocks");
        if (blockSection == null) return;
        Vector3i vector = new Vector3i();

        for (int ix = 0; ix < level.getRoomSize(); ix++) {
            vector.x = ix;
            for (int iy = 0; iy < level.getRoomHeight(); iy++) {
                vector.y = iy;
                for (int iz = 0; iz < level.getRoomSize(); iz++) {
                    vector.z = iz;

                    Block block = world.getBlockAt(loc.getBlockX() + ix, loc.getBlockY() + iy, loc.getBlockZ() + iz);
                    BlockData blockData = block.getBlockData();
                    if (blockData.getMaterial().equals(Material.AIR)) continue;

                    RoomBlock roomBlock = RoomBlocks.get(block);
                    if (roomBlock == null) continue;
                    RoomBlockData roomBlockData = new RoomBlockData(roomBlock, roomBlock.getData(block));
                    blocks.put(vector, roomBlockData);
                    blockSection.set(vector.x + "," + vector.y + "," + vector.z, roomBlock.getNamespace() + ":" + roomBlockData.data);
                }
            }
        }
        Configs.save("levels");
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

    public enum RoomType {
        ENTRY(0),
        BOSS(1),
        OPEN_SPACE(2),
        ONE_WALL(3),
        TUNNEL(4),
        CORNER(5),
        DEAD_END(6);

        public final int id;

        RoomType(int id) {
            this.id = id;
        }
    }

    public record RoomBlockData(RoomBlock block, String data) {
    }

}
