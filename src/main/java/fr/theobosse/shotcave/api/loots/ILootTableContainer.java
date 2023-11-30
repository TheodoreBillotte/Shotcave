package fr.theobosse.shotcave.api.loots;

import fr.theobosse.shotcave.api.game.IGame;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public interface ILootTableContainer {

    String getName();

    ArrayList<ItemStack> getRandomItems(IGame game);
    ArrayList<ILootEntry> getLootEntries();
    IRandomLaw getRandomLaw();

    ArrayList<Item> dropRandomItems(IGame game, Location location);
    ArrayList<Item> dropRandomItems(IGame game, Location location, boolean showNametags);

}
