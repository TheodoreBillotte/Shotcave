package fr.theobosse.shotcave.event;

import fr.theobosse.shotcave.api.manager.CollectibleManager;
import com.sk89q.jchronic.tags.Scalar;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.object.collectible.CollectibleStack;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.manager.GameManager;
import fr.theobosse.shotcave.object.ShopDisplay;
import fr.theobosse.shotcave.object.collectible.Collectible;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import jline.internal.Log;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;

public class ItemEvent implements Listener {
    @EventHandler
    public void itemMerge(ItemMergeEvent event) {
        Item itemMain = event.getEntity();
        Item itemTarget = event.getTarget();

        boolean isMainCollectible = CollectibleManager.isValidCollectible(itemMain);
        boolean isTargetCollectible = CollectibleManager.isValidCollectible(itemTarget);
        if (!isMainCollectible && !isTargetCollectible) {
            return;
        }
        if (isMainCollectible != isTargetCollectible) {
            // If non-collectible attempts to merge with collectible
            event.setCancelled(true);
            return;
        }
        Collectible collectibleMain = CollectibleManager.getCollectible(itemMain);
        Collectible collectibleTarget = CollectibleManager.getCollectible(itemTarget);
        if (collectibleMain != collectibleTarget) {
            event.setCancelled(true);
            LoggerUtil.warning("Collectibles of different types (" + collectibleMain.getCollectibleId() + " and " + collectibleTarget + ") attempted to merge");
            return;
        }
        if (!(collectibleMain instanceof CollectibleStack)) {
            return;
        }

        DataContainer dataMain = new DataContainer(itemMain);
        DataContainer dataTarget = new DataContainer(itemTarget);

        int amountMain = collectibleMain.getAmount(itemMain);
        int amountMerged = collectibleTarget.getAmount(itemTarget);

        dataTarget.setInt("amount", amountMain + amountMerged);
        ItemStack itemStackTarget = itemTarget.getItemStack();
        itemStackTarget.setAmount(1);
        itemTarget.setItemStack(itemStackTarget);

        itemMain.getItemStack().setAmount(0);
        itemMain.remove();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void itemInteracted(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        IGamePlayer gamePlayer = GameManager.getGamePlayerStatic(player);
        if (gamePlayer == null)
            return;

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
            cancelEvent = onCollectibleInteract(item, gamePlayer);
        }

        event.setCancelled(cancelEvent);
    }

    private boolean onCollectibleInteract(Item item, IGamePlayer player) {
        Collectible collectible = CollectibleManager.getCollectible(item);
        if (collectible == null)
            return false;

        if (!collectible.getCollectMethod().isRightClick())
            return false;

        IDataContainer data = new DataContainer(item);
        if (!data.containsLong("drop-time-millis"))
            return false;
        if (System.currentTimeMillis() - data.getLong("drop-time-millis") <= collectible.getCollectDelayMillis())
            return false;

        return collectible.collect(item, player, CollectMethod.RIGHT_CLICK);
    }


    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerPickupCollectible(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        // Check if player is not ghost
        IGamePlayer gamePlayer = GameManager.getGamePlayerStatic(player);
        if (gamePlayer != null && gamePlayer.isGhost()) {
            event.setCancelled(true);
            return;
        }

        // Check if player item is collectible
        Item item = event.getItem();
        DataContainer itemEntData = new DataContainer(item);
        // FIXME: SCOTCH: faire une classe générique pour collectible qui regroupe
        if (!(itemEntData.containsString("type") && itemEntData.getString("type").equals("collectible-entity")))
            return;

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
        if (collectMethod.isSneak() && !player.isSneaking()) {
            return;
        }
        DataContainer data = new DataContainer(item);
        if (!data.containsLong("drop-time-millis"))
            return;
        if (System.currentTimeMillis() - data.getLong("drop-time-millis") <= collectible.getCollectDelayMillis())
            return;

        collectible.collect(event.getItem(), gamePlayer, collectMethod.isSneak() ? CollectMethod.SNEAK : CollectMethod.INSTANT);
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
