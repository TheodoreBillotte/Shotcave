package fr.ninesliced.shotcave.api.loots;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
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
