package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.death.Death;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.PlayerManager;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

public class GamePlayerEvent implements Listener {
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null)
            return;
        event.setKeepInventory(true);
        event.setKeepLevel(true);
        event.getDrops().clear();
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
}
