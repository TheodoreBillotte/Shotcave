package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class CollectibleEvent implements Listener {
    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        // Check if player is not ghost
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer != null && gamePlayer.isGhost()) {
            event.setCancelled(true);
            return;
        }

        // Check if player item is collectible
        ItemStack itemStack = event.getItem().getItemStack();
        if (!Collectible.isValidCollectible(itemStack))
            return;

        DataManager itemDataManager = new DataManager(itemStack);
        Collectible collectible = Collectible.getCollectible(itemDataManager.getString("collectible-id"));
        assert collectible != null;

        if (collectible.isSneakToCollect() && !player.isSneaking()) {
            event.setCancelled(true);
            return;
        }

        collectible.onPickup(event);
    }
}
