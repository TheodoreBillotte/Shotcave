package fr.theobosse.roguelike.generation;

import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import fr.theobosse.roguelike.tools.Configs;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.List;

public class Room {

    private final String name;
    private final RoomType type;
    private final List<RoomBlock> blocks;

    public Room(Level level, ConfigurationSection section) {
        this.name = section.getName();
        this.type = RoomType.valueOf(section.getString("type", "NORMAL").toUpperCase());

        this.blocks = new ArrayList<>();
        section.getStringList("blocks").forEach(s -> {
            String[] data = s.split(";");
            String[] coords = data[1].split(",");
            blocks.add(new RoomBlock(Bukkit.createBlockData(data[0]), new Vector3i(
                    Integer.parseInt(coords[0]),
                    Integer.parseInt(coords[1]),
                    Integer.parseInt(coords[2])
            )));
        });
    }

    public Room(Level level, String name, Region region) {
        this.name = name;
        this.type = RoomType.NORMAL;
        this.blocks = new ArrayList<>();

        if (region == null || region.getWorld() == null) return;
        World world = Bukkit.getWorld(region.getWorld().getName());
        if (world == null) return;

        YamlConfiguration levels = Configs.getConfig("levels");
        ConfigurationSection section = levels.getConfigurationSection(level.getName());
        if (section == null) return;
        if (!section.contains("rooms"))
            section.createSection("rooms");
        section = section.getConfigurationSection("rooms");
        if (section == null) return;
        if (!section.contains(name))
            section.createSection(name);
        section = section.getConfigurationSection(name);
        if (section == null) return;
        section.set("type", "NORMAL");
        BlockVector3 minPoint = region.getMinimumPoint();

        List<String> configBlocks = new ArrayList<>();
        region.forEach(vector -> {
            BlockData blockData = world.getBlockAt(vector.getBlockX(), vector.getBlockY(), vector.getBlockZ()).getBlockData();

            if (blockData.getMaterial().equals(Material.AIR)) return;

            Vector3i vector3 = new Vector3i(
                    vector.getBlockX() - minPoint.getBlockX(),
                    vector.getBlockY() - minPoint.getBlockY(),
                    vector.getBlockZ() - minPoint.getBlockZ()
            );

            blocks.add(new RoomBlock(blockData, vector3));
            configBlocks.add(blockData.getAsString() + ";" + vector3.x + "," + vector3.y + "," + vector3.z);
        });
        section.set("blocks", configBlocks);
        Configs.save("levels");
    }

    public String getName() {
        return name;
    }

    public RoomType getType() {
        return type;
    }

    public List<RoomBlock> getBlocks() {
        return blocks;
    }

    public enum RoomType {
        ENTRY(0),
        BOSS(1),
        NORMAL(2);

        public final int id;

        RoomType(int id) {
            this.id = id;
        }
    }

    public record RoomBlock(BlockData data, Vector3i vec){}

}
