package fr.ninesliced.shotcave.api.game.death;

import org.bukkit.inventory.ItemStack;

public interface ICorpse {

    ItemStack[] getInventory();
    double getTimeLeftMillis();
    ICorpseRunnable getRunnable();

}
