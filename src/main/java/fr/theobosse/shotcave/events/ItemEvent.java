package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.api.objects.collectibles.CollectMethod;
import fr.theobosse.shotcave.objects.ShopDisplay;
import fr.theobosse.shotcave.objects.collectibles.Collectible;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.objects.collectibles.CollectibleManager;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.RayTraceResult;

public class ItemEvent implements Listener {
    @EventHandler(priority = EventPriority.LOWEST)
    public void itemInteracted(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(), player.getEyeLocation().getDirection(),
                5, 0.3, (e) -> e instanceof Item
        );

        if (result == null || !(result.getHitEntity() instanceof Item item))
            return;

        DataContainer data = new DataContainer(item);
        if (!CollectibleManager.isValidCollectible(item))
            return;

        boolean cancelEvent;
        if (data.getBoolean("is-shopdisplay")) {
            cancelEvent = true;
            boolean sellSuccess = ShopDisplay.sell(item, player);
            if (!sellSuccess) {
                player.playSound(item, Sound.ENTITY_VILLAGER_NO, 1, 1);
            }
        } else {
            cancelEvent = onCollectibleInteract(item, player);
        }

        event.setCancelled(cancelEvent);
    }

    private boolean onCollectibleInteract(Item item, Player player) {
        Collectible collectible = CollectibleManager.getCollectible(item);
        if (collectible == null)
            return false;

        if (collectible.getCollectMethod() != CollectMethod.RIGHT_CLICK)
            return false;

        return collectible.collect(item, player);
    }


    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerPickupCollectible(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        // Check if player is not ghost
        IGamePlayer gamePlayer = GameManager.getGamePlayer(player);
        if (gamePlayer != null && gamePlayer.isGhost()) {
            event.setCancelled(true);
            return;
        }

        // Check if player item is collectible
        Item item = event.getItem();
        DataContainer itemEntData = new DataContainer(item);
        // FIXME: SCOTCH: faire une classe générique pour collectible qui regroupe

        if (!itemEntData.containsString("type")) {
            return;
        }
        if (!itemEntData.getString("type").equals("collectible-entity")) {
            return;
        }

        // SCOTCH
        Collectible collectible;
        if (itemEntData.getString("collectible-id") == null) {
            collectible = CollectibleManager.getCollectible("item");
        } else {
            collectible = CollectibleManager.getCollectible(itemEntData.getString("collectible-id"));
        }
        assert collectible != null;

        event.setCancelled(true);

        CollectMethod collectMethod = collectible.getCollectMethod();
        if (collectMethod == CollectMethod.SNEAK && !player.isSneaking()) {
            return;
        }

        if (collectMethod == CollectMethod.RIGHT_CLICK) {
            //TODO: won't work if we add more collect methods
            return;
        }

        collectible.collect(event.getItem(), player);
    }


    @EventHandler
    public void disableShopDisplayDespawn(ItemDespawnEvent event) {
        if (ShopDisplay.isShopDisplay(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void disableCollectibleDespawn(ItemDespawnEvent event) {
        if (CollectibleManager.isValidCollectible(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void disableShopDisplayCollect(EntityPickupItemEvent event) {
        if (ShopDisplay.isShopDisplay(event.getItem())) {
            event.setCancelled(true);
        }
    }
}
