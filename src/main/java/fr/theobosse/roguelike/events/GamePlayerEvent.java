package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.sound.SoundPlayer;
import org.bukkit.*;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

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
        Bukkit.getScheduler().runTaskLater(RogueLike.instance, () -> player.teleport(deathLocation), 4);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void playerDamaged(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damager && event.getEntity() instanceof Player victim))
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

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteractWorld(PlayerInteractEvent event) {
        GamePlayer gamePlayer = GameManager.getGamePlayer(event.getPlayer());
        if (gamePlayer == null || event.getClickedBlock() == null)
            return;

        Material blockType = event.getClickedBlock().getType();
        if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && (
                blockType.equals(Material.CAVE_VINES) || blockType.equals(Material.CAVE_VINES_PLANT) ||
                blockType.equals(Material.BARREL)
        )) {
            event.setCancelled(true);
            return;
        }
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


    @EventHandler(priority = EventPriority.LOW)
    public void limitWeaponSlots(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        ItemStack itemStack = event.getItem().getItemStack();

        // Check if player item is weapon
        if (gamePlayer == null || !Weapon.isWeapon(itemStack))
            return;
        if (gamePlayer.isGhost()) {
            event.setCancelled(true);
            return;
        }

        event.setCancelled(true);
        int maxWeapons = gamePlayer.getGame().getStructure().getMaxWeapons();
        for (int i = 0; i < maxWeapons; i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item == null || item.getType().equals(Material.AIR)) {
                player.getInventory().setItem(i, itemStack);
                event.getItem().remove();
                return;
            }
        }
    }

    @EventHandler
    public void inventoryWeaponMoveEvent(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player))
            return;
        int slot = event.getSlot();
        ItemStack itemStack = event.getCursor();
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null || !Weapon.isWeapon(itemStack))
            return;
        if (slot < 0 || slot >= gamePlayer.getGame().getStructure().getMaxWeapons()) {
            new SoundPlayer(Sound.ENTITY_VILLAGER_NO, 10, 1, 0).play(player, player.getLocation());
        }
    }

    @EventHandler
    public void playerFallDamageEvent(EntityDamageEvent event) {
        if (!event.getCause().equals(EntityDamageEvent.DamageCause.FALL) || !(event.getEntity() instanceof Player player))
            return;
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void gamePlayerJoinEvent(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer == null) return;
        player.setGameMode(GameMode.ADVENTURE);
        gamePlayer.onDeath();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void disableGhostPlayerDrop(PlayerDropItemEvent event) {
        Item item = event.getItemDrop();
        item.setGlowing(true);
    }

    @EventHandler
    public void disableItemDurability(PlayerItemDamageEvent event) {
        Weapon weapon = Weapon.getWeapon(event.getPlayer());
        if (weapon != null) {
            event.setCancelled(true);
        }
    }
}
