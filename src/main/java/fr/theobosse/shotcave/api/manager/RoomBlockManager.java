package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import fr.theobosse.shotcave.api.generation.rooms.room_block.MinecraftBlock;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.HashMap;

public class RoomBlockManager {

    private static final MinecraftBlock MINECRAFT_BLOCK = new MinecraftBlock();

    private static final HashMap<String, IRoomBlock> blocks = new HashMap<>();

    public static void register(IRoomBlock block) {
        blocks.put(block.getNamespace(), block);
    }

    @Nullable
    public static IRoomBlock get(String namespace) {
        IRoomBlock block = blocks.get(namespace);
        return block == null ? MINECRAFT_BLOCK : block;
    }

    public static @NotNull IRoomBlock get(Block block) {
        for (IRoomBlock roomBlock : blocks.values())
            if (roomBlock.getData(block) != null)
                return roomBlock;
        return MINECRAFT_BLOCK;
    }

}
