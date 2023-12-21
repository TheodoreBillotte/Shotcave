package fr.theobosse.shotcave.api.loots;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public interface IRandomLaw {


    ArrayList<ItemStack> getRandomItems(IGame game, ArrayList<ILootEntry> lootEntries);

    ArrayList<IGameEntity> dropRandomItems(IGame game, ArrayList<ILootEntry> lootEntries, Location location, boolean showNametags);

}
