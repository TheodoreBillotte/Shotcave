package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.PlayerManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.*;

public class GamePlayerEvent implements Listener {
    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerInteractions(PlayerInteractEvent event) {
        if (PlayerManager.isGhost(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && PlayerManager.isGhost(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerDrop(PlayerDropItemEvent event) {
        if (PlayerManager.isGhost(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerEntityInteraction(PlayerInteractEntityEvent event) {
        if (PlayerManager.isGhost(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void disableOffHand(PlayerSwapHandItemsEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void disableArmorStandInteractions(PlayerArmorStandManipulateEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PlayerManager.onFaint(player);
    }

    @EventHandler
    public void onStarve(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null)
            return;
        event.setFoodLevel(20);
    }

}
