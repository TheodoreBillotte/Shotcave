package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.manager.GameManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class GhostListener implements Listener {
    private static boolean isGhost(Player player) {
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        return gamePlayer != null && gamePlayer.isGhost();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerInteractions(PlayerInteractEvent event) {
        if (isGhost(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && isGhost(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && isGhost(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerDrop(PlayerDropItemEvent event) {
        if (isGhost(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerEntityInteraction(PlayerInteractEntityEvent event) {
        if (isGhost(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player && isGhost(player)) {
            event.setCancelled(true);
        }
        if (event.getEntity() instanceof Player player && isGhost(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerTargeting(EntityTargetEvent event) {
        if (event.getTarget() instanceof Player player && isGhost(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player && isGhost(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player && isGhost(player)) {
            event.setCancelled(true);
        }
    }
}
