package fr.bytebroth.shotcave.api.loots;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.object.entity.IGameEntity;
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
