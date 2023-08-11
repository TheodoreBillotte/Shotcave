package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.tools.ActionUtil;
import net.minecraft.world.level.block.CaveVinesBlock;
import org.apache.commons.lang3.event.EventUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;

public class GamePlayerEvent implements Listener {
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null)
            return;

        player.setBedSpawnLocation(player.getLocation(), true);
        event.setKeepInventory(true);
        event.setKeepLevel(true);
        event.getDrops().clear();
        event.setDeathMessage(null);

        Location deathLocation = event.getEntity().getLocation();
        gamePlayer.onFaint();
        player.spigot().respawn();
        Bukkit.getScheduler().runTaskLater(RogueLike.instance, () -> {
            player.teleport(deathLocation);
        }, 4);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void playerDamaged(EntityDamageByEntityEvent event) {
        if (! (event.getDamager() instanceof Player damager && event.getEntity() instanceof Player victim))
            return;
        if (GameManager.getGame(damager) == null || GameManager.getGame(victim) == null)
            return;
        if (GameManager.getGame(damager) == GameManager.getGame(victim)) {
            event.setCancelled(true);
        }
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

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteractWorld(PlayerInteractEvent event) {
        GamePlayer gamePlayer = GameManager.getGamePlayer(event.getPlayer());
        if (gamePlayer == null || event.getClickedBlock() == null)
            return;

//        Material blockType = event.getClickedBlock().getType();
//        if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && (
//                blockType.equals(Material.CAVE_VINES) || blockType.equals(Material.CAVE_VINES_PLANT)
//        )) {
//            event.setCancelled(true);
//            return;
//        }
    }

    @EventHandler
    public void disableOffHand(PlayerSwapHandItemsEvent event) {
        if (GameManager.isGamePlayer(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler
    public void disableArmorStandInteractions(PlayerArmorStandManipulateEvent event) {
        if (GameManager.isGamePlayer(event.getPlayer()))
            event.setCancelled(true);
    }

    /*
    @EventHandler
    public void limitWeaponSlots(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        // Check if player item is weapon
        ItemStack itemStack = event.getItem().getItemStack();
        if (!Weapon.isWeapon(itemStack))
            return;

        if (player.getInventory().getHeldItemSlot() >= 3) {
            event.setCancelled(true);
        }
        if (!player.getInventory().getItemInMainHand().getType().equals(Material.AIR)) {
            event.setCancelled(true);
        }
    } */

    @EventHandler
    public void playerFallDamageEvent(EntityDamageEvent event) {
        if (!event.getCause().equals(EntityDamageEvent.DamageCause.FALL) || !(event.getEntity() instanceof Player player)) return;
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null) return;
        event.setCancelled(true);
    }
}
