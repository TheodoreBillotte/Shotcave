package fr.theobosse.shotcave.api.loots;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public interface ILootTableContainer {

    String getName();

    ArrayList<ItemStack> getRandomItems(IGame game);
    ArrayList<ILootEntry> getLootEntries();
    IRandomLaw getRandomLaw();

    ArrayList<IGameEntity> dropRandomItems(IGame game, Location location);
    ArrayList<IGameEntity> dropRandomItems(IGame game, Location location, boolean showNametags);

}
