package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.ShopDisplay;
import fr.theobosse.roguelike.objects.collectibles.CollectMethod;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;

public class ItemEvent implements Listener {
    @EventHandler(priority = EventPriority.LOWEST)
    public void itemInteracted(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(), player.getEyeLocation().getDirection(),
                5, 0.6, (e) -> e instanceof Item
        );

        if (result == null || !(result.getHitEntity() instanceof Item item))
            return;

        DataManager data = new DataManager(item);
        if (!data.containsString("type"))
            return;

        boolean cancelEvent = true;
        switch (data.getString("type")) {
            case "shopdisplay" -> onShopDisplayInteract(item, player);
            case "collectible-entity" -> onCollectibleInteract(item, player);
            default -> cancelEvent = false;
        }
        event.setCancelled(cancelEvent);
    }

    private void onCollectibleInteract(Item item, Player player) {
        Collectible collectible = Collectible.getCollectible(item);
        if (collectible == null)
            return;

        if (collectible.getCollectMethod() == CollectMethod.RIGHT_CLICK)
            collectible.onPickup(item, player);
    }

    private void onShopDisplayInteract(Item item, Player player) {
        boolean success = ShopDisplay.buy(item, player);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerPickupCollectible(EntityPickupItemEvent event) {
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
        DataManager itemDataManager = new DataManager(itemStack);

        if (Armor.isArmor(itemStack) && !itemDataManager.getBoolean("picked-up")){
//            player.sendMessage("§aRare Drop : §e"+ itemStack.getItemMeta().getDisplayName());
            itemDataManager.setBoolean("picked-up", true);
        }

        if (!Collectible.isValidCollectible(itemStack))
            return;

        Collectible collectible = Collectible.getCollectible(itemDataManager.getString("collectible-id"));
        assert collectible != null;

        if (collectible.getCollectMethod() == CollectMethod.SNEAK && !player.isSneaking()) {
            event.setCancelled(true);
            return;
        }

        if (collectible.getCollectMethod() != CollectMethod.INSTANT) {
            event.setCancelled(true);
            return;
        }

        event.setCancelled(true);
        collectible.onPickup(event.getItem(), player);
    }


    @EventHandler
    public void disableShopDisplayDespawn(ItemDespawnEvent event) {
        if (ShopDisplay.isShopDisplay(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void disableCollectibleDespawn(ItemDespawnEvent event) {
        if (Collectible.isValidCollectible(event.getEntity().getItemStack())) {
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
