package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.ShopDisplay;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.RayTraceResult;

public class ShopDisplayEvent implements Listener {
    @EventHandler(priority = EventPriority.LOWEST)
    public void bought(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(), player.getEyeLocation().getDirection(),
                5, 0.6, ShopDisplay::isShopDisplay
        );

        if (result != null && result.getHitEntity() instanceof Item item) {
            event.setCancelled(true);
            boolean success = ShopDisplay.buy(item, player);
        }
    }

    @EventHandler
    public void itemDespawn(ItemDespawnEvent event) {
        if (ShopDisplay.isShopDisplay(event.getEntity())) {
            event.setCancelled(true);
        }
    }
    @EventHandler
    public void itemCollect(EntityPickupItemEvent event) {
        if (ShopDisplay.isShopDisplay(event.getItem())) {
            event.setCancelled(true);
        }
    }
}
