package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.generation.rooms.IRoomBlock;
import fr.ninesliced.shotcave.api.manager.IRoomBlockManager;
import fr.ninesliced.shotcave.generation.roomblock.MinecraftBlock;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class RoomBlockManager implements IRoomBlockManager {
    private static RoomBlockManager instance;

    public static RoomBlockManager getInstance() {
        if (instance == null)
            instance = new RoomBlockManager();
        return instance;
    }

    private final MinecraftBlock MINECRAFT_BLOCK = new MinecraftBlock();

    private final HashMap<String, IRoomBlock> blocks = new HashMap<>();

    public void register(IRoomBlock block) {
        blocks.put(block.getNamespace(), block);
    }

    public IRoomBlock get(String namespace) {
        IRoomBlock block = blocks.get(namespace);
        return block == null ? MINECRAFT_BLOCK : block;
    }

    public @NotNull IRoomBlock get(Block block) {
        for (IRoomBlock roomBlock : blocks.values())
            if (roomBlock.getData(block) != null)
                return roomBlock;
        return MINECRAFT_BLOCK;
    }
}
