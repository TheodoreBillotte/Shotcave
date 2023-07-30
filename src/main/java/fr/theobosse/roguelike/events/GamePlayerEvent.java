package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.PlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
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
        event.getPlayer().sendMessage("ent interact");
        if (PlayerManager.isGhost(event.getPlayer())) {
            event.getPlayer().sendMessage("no ent interact");
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player && PlayerManager.isGhost(player)) {
            event.setCancelled(true);
        }
        if (event.getEntity() instanceof Player player && PlayerManager.isGhost(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerTargeting(EntityTargetEvent event) {
        if (event.getTarget() instanceof Player player && PlayerManager.isGhost(player)) {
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
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null)
            return;
        event.setKeepInventory(true);
        event.getDrops().clear();
        event.setKeepLevel(true);
        event.setDeathMessage(null);

        Location deathLocation = event.getEntity().getLocation();
        PlayerManager.onFaint(player);
        Bukkit.getScheduler().runTaskLater(RogueLike.instance, () -> {
            player.spigot().respawn();
            player.teleport(deathLocation);
        }, 4);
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

    @EventHandler
    public void onRegen(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null)
            return;
        event.setCancelled(!gamePlayer.getGame().getStructure().canRegen());
    }
}
