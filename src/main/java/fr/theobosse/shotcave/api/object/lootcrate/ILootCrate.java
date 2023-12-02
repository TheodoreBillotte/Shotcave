package fr.theobosse.shotcave.api.object.lootcrate;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.loots.ILootTableContainer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public interface ILootCrate {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    String getId();
    String getLootTableId();

    @Nullable
    ILootTableContainer getLootTable();
    Material getBlockMaterial();


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    void open(Block block, LivingEntity opener);
    void create(Location loc);
    void breakBlock(Block block);

}
