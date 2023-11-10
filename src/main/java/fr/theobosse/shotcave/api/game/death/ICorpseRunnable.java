package fr.theobosse.shotcave.api.game.death;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;

public interface ICorpseRunnable {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    double getTimeLeftMillis();
    ArmorStand getArmorStand();
    ArmorStand getProgressBar();
    ItemStack[] getInventory();


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    void revivePlayer(IGamePlayer reviver);
    void stop();
    void run();

}
