package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.ShopDisplay;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.FluidCollisionMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.RayTraceResult;

public class ShopDisplayEvent implements Listener {
    @EventHandler
    public void bought(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        DebugUtil.broadcast("r clicked");

        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(), player.getEyeLocation().getDirection(),
                5, 0.5, ShopDisplay::isShopDisplay
        );

        if (result != null && result.getHitEntity() instanceof Item item) {
            ShopDisplay.onBuy(item, player);
        }
    }
}
