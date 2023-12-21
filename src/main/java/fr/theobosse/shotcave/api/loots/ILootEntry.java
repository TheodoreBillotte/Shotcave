package fr.theobosse.shotcave.api.loots;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public interface ILootEntry {

    ArrayList<IGameEntity> dropItems(IGame game, Location location, boolean showNametags);
    ItemStack getItemStack(IGame game);

    int getRandomAmount(IGame game);
    double getMaxAmount();
    double getMinAmount();
    double getAmountGrow();
    double getProbability();
    int getWeight();

}
