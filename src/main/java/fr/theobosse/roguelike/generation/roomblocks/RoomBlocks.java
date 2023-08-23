package fr.theobosse.roguelike.generation.roomblocks;

import org.bukkit.block.Block;

import javax.annotation.Nullable;
import java.util.HashMap;

public class RoomBlocks {

    private static final HashMap<String, RoomBlock> blocks = new HashMap<>();

    public static void register(RoomBlock block) {
        blocks.put(block.getNamespace(), block);
    }

    @Nullable
    public static RoomBlock get(String namespace) {
        return blocks.get(namespace);
    }

    @Nullable
    public static RoomBlock get(Block block) {
        for (RoomBlock roomBlock : blocks.values()) {
            if (!(roomBlock instanceof MinecraftBlock) && roomBlock.getData(block) != null)
                return roomBlock;
        }
        return blocks.get("minecraft");
    }

}
