package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.collectible.CollectMethod;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.object.ShopDisplay;
import fr.ninesliced.shotcave.object.collectible.Collectible;
import fr.ninesliced.shotcave.object.collectible.CollectibleStack;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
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

public class ItemListener implements Listener {
    @EventHandler
    public void itemMerge(ItemMergeEvent event) {
        Item itemMain = event.getEntity();
        Item itemTarget = event.getTarget();

        boolean isMainCollectible = CollectibleManager.getInstance().isValidCollectible(itemMain);
        boolean isTargetCollectible = CollectibleManager.getInstance().isValidCollectible(itemTarget);
        if (!isMainCollectible && !isTargetCollectible) {
            return;
        }
        if (isMainCollectible != isTargetCollectible) {
            // If non-collectible attempts to merge with collectible
            event.setCancelled(true);
            return;
        }
        Collectible collectibleMain = CollectibleManager.getInstance().getCollectible(itemMain);
        Collectible collectibleTarget = CollectibleManager.getInstance().getCollectible(itemTarget);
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
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null || gamePlayer.isGhost())
            return;

        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(), player.getEyeLocation().getDirection(),
                5, 0.3, (e) -> e instanceof Item
        );

        if (result == null || !(result.getHitEntity() instanceof Item item))
            return;

        DataContainer data = new DataContainer(item);
        if (!CollectibleManager.getInstance().isValidCollectible(item))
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
        Collectible collectible = CollectibleManager.getInstance().getCollectible(item);
        if (collectible == null)
            return false;

        if (!collectible.isCollectMethodRightClick())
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
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null)
            return;
        if (gamePlayer.isGhost()) {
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
            collectible = CollectibleManager.getInstance().getCollectible("item");
        } else {
            collectible = CollectibleManager.getInstance().getCollectible(itemEntData.getString("collectible-id"));
        }
        assert collectible != null;

        event.setCancelled(true);

        if (collectible.isCollectMethodSneak() && !player.isSneaking())
            return;
        if (!(collectible.isCollectMethodSneak() || collectible.isCollectMethodInstant()))
            return;

        DataContainer data = new DataContainer(item);
        if (!data.containsLong("drop-time-millis"))
            return;
        if (System.currentTimeMillis() - data.getLong("drop-time-millis") <= collectible.getCollectDelayMillis())
            return;

        collectible.collect(event.getItem(), gamePlayer, collectible.isCollectMethodSneak() ? CollectMethod.SNEAK : CollectMethod.INSTANT);
    }


    @EventHandler
    public void disableShopDisplayDespawn(ItemDespawnEvent event) {
        if (ShopDisplay.isShopDisplay(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void disableCollectibleDespawn(ItemDespawnEvent event) {
        if (CollectibleManager.getInstance().isValidCollectible(event.getEntity())) {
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
