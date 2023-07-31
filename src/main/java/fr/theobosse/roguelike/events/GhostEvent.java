package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.*;

public class GhostEvent implements Listener {
    private static boolean isGhost(Player player) {
        DataManager dataManager = new DataManager(player);
        return dataManager.containsBoolean("is-ghost") && dataManager.getBoolean("is-ghost");
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerInteractions(PlayerInteractEvent event) {
        if (isGhost(event.getPlayer())) {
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

    @EventHandler
    public void disableOffHand(PlayerSwapHandItemsEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void disableArmorStandInteractions(PlayerArmorStandManipulateEvent event) {
        event.setCancelled(true);
    }
}
