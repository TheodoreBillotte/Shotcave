package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.objects.lootcrates.LootCrate;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.joml.Vector3i;

public class LootcrateBlock implements RoomBlock {

    @Override
    public String getNamespace() {
        return "lootcrate";
    }

    @Override
    public void spawnBlock(Game game, Level level, Location loc, String data, Vector3i pos) {
        LootCrate lootCrate = LootCrate.getLootCrate(data);
        if (lootCrate == null) return;
        lootCrate.create(loc);
    }

    @Override
    public String getData(Block block) {
        LootCrate lootCrate = LootCrate.getLootCrate(block);
        if (lootCrate == null) return null;
        return lootCrate.getId();
    }
}
