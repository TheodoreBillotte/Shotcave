package fr.theobosse.shotcave.generation.roomblocks;

import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import org.bukkit.block.Block;

import javax.annotation.Nullable;
import java.util.HashMap;

public class RoomBlocks {

    private static final HashMap<String, IRoomBlock> blocks = new HashMap<>();

    public static void register(IRoomBlock block) {
        blocks.put(block.getNamespace(), block);
    }

    @Nullable
    public static IRoomBlock get(String namespace) {
        return blocks.get(namespace);
    }

    @Nullable
    public static IRoomBlock get(Block block) {
        for (IRoomBlock roomBlock : blocks.values()) {
            if (!(roomBlock instanceof MinecraftBlock) && roomBlock.getData(block) != null)
                return roomBlock;
        }
        return blocks.get("minecraft");
    }

}
