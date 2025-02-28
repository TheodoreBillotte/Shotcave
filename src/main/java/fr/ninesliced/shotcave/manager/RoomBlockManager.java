package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.generation.rooms.IRoomBlock;
import fr.ninesliced.shotcave.api.manager.IRoomBlockManager;
import fr.ninesliced.shotcave.generation.roomblock.MinecraftBlock;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class RoomBlockManager implements IRoomBlockManager {

    private static final MinecraftBlock MINECRAFT_BLOCK = new MinecraftBlock();

    private static final HashMap<String, IRoomBlock> blocks = new HashMap<>();

    public static void registerStatic(IRoomBlock block) {
        blocks.put(block.getNamespace(), block);
    }

    public static IRoomBlock getStatic(String namespace) {
        IRoomBlock block = blocks.get(namespace);
        return block == null ? MINECRAFT_BLOCK : block;
    }

    public static @NotNull IRoomBlock getStatic(Block block) {
        for (IRoomBlock roomBlock : blocks.values())
            if (roomBlock.getData(block) != null)
                return roomBlock;
        return MINECRAFT_BLOCK;
    }

    @Override
    public @NotNull IRoomBlock get(Block block) {
        return getStatic(block);
    }

    @Override
    public IRoomBlock get(String namespace) {
        return getStatic(namespace);
    }

    @Override
    public void register(IRoomBlock block) {
        registerStatic(block);
    }
}
