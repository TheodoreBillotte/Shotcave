package fr.ninesliced.shotcave.api.loots;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public interface IRandomLaw {


    ArrayList<ItemStack> getRandomItems(IGame game, ArrayList<ILootEntry> lootEntries);

    ArrayList<IGameEntity> dropRandomItems(IGame game, ArrayList<ILootEntry> lootEntries, Location location, boolean showNametags);

}
