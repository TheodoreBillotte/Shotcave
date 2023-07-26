package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;

public class CollectibleEvent implements Listener {
    @EventHandler
    public void onPlayerPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;

        // Check if player item is collectible
        ItemStack itemStack = event.getItem().getItemStack();
        if (! Collectible.isValidCollectible(itemStack))
            return;

        DataManager itemDataManager = new DataManager(itemStack);
        Collectible collectible = Collectible.getCollectible(itemDataManager.getString("collectible-id"));
        assert collectible != null;

        collectible.onPickup(event);
    }
}
