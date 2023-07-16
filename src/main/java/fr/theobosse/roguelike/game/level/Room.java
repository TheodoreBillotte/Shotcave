package fr.theobosse.roguelike.game.level;

import org.bukkit.Bukkit;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.List;

public class Room {

    private final String name;
    private final RoomType type;
    private final List<RoomBlock> blocks;

    public Room(ConfigurationSection section) {
        this.name = section.getName();
        this.type = RoomType.valueOf(section.getString("type", "NORMAL").toUpperCase());

        this.blocks = new ArrayList<>();
        section.getStringList("blocks").forEach(s -> {
            String[] data = s.split(":");
            String[] coords = data[1].split(",");
            blocks.add(new RoomBlock(Bukkit.createBlockData(data[0]), new Vector3i(
                    Integer.parseInt(coords[0]),
                    Integer.parseInt(coords[1]),
                    Integer.parseInt(coords[2])
            )));
        });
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

    private static enum RoomType {
        ENTRY,
        BOSS,
        NORMAL
    }
    
    public static class RoomBlock {

        public final BlockData data;
        public final Vector3i vec;

        public RoomBlock(BlockData data, Vector3i vec) {
            this.data = data;
            this.vec = vec;
        }
    }

}
