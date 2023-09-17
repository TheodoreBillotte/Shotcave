package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.ShopDisplay;
import fr.theobosse.roguelike.objects.collectibles.CollectMethod;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.antlr.runtime.debug.DebugTokenStream;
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
                5, 0.3, (e) -> e instanceof Item
        );

        if (result == null || !(result.getHitEntity() instanceof Item item))
            return;

        DataManager data = new DataManager(item);
        //FIXEME: use isColelctible
        if (!data.containsString("type"))
            return;
        if (!data.getString("type").equals("collectible-entity"))
            return;

        boolean cancelEvent = false;
        if (data.getBoolean("is-shopdisplay")) {
            cancelEvent = true;
            onShopDisplayInteract(item, player);
        } else {
            cancelEvent = onCollectibleInteract(item, player);
        }

        event.setCancelled(cancelEvent);
    }

    private boolean onCollectibleInteract(Item item, Player player) {
        Collectible collectible = Collectible.getCollectible(item);
        if (collectible == null)
            return false;

        if (collectible.getCollectMethod() != CollectMethod.RIGHT_CLICK)
            return false;

        return collectible.collect(item, player);
    }

    private boolean onShopDisplayInteract(Item item, Player player) {
        return ShopDisplay.buy(item, player);
    }

//
//    @EventHandler(priority = EventPriority.LOW)
//    public void limitWeaponSlots(EntityPickupItemEvent event) {
//        if (!(event.getEntity() instanceof Player player))
//            return;
//
//        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
//        ItemStack itemStack = event.getItem().getItemStack();
//
//        // Check if player item is weapon
//        if (gamePlayer == null || !Weapon.isWeapon(itemStack))
//            return;
//        if (gamePlayer.isGhost()) {
//            event.setCancelled(true);
//            return;
//        }
//
//        event.setCancelled(true);
//        boolean success = gamePlayer.giveWeapon(itemStack);
//        if (success) {
//            event.getItem().remove();
//        }
//    }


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

//        if (Armor.isArmor(itemStack) && !stackData.getBoolean("picked-up")){
////            player.sendMessage("§aRare Drop : §e"+ itemStack.getItemMeta().getDisplayName());
//            stackData.setBoolean("picked-up", true);
//        }

        Item item = event.getItem();
        DataManager itemEntData = new DataManager(item);
        // FIXME: SCOTCH: faire une classe générique pour collectible qui regroupe
//        if (!Collectible.isValidCollectible(itemStack))
//            return;
        if (!itemEntData.containsString("type")) {
            return;
        }
        if (!itemEntData.getString("type").equals("collectible-entity")) {
            return;
        }

        // SCOTCH
        Collectible collectible;
        if (itemEntData.getString("collectible-id") == null) {
            collectible = Collectible.getCollectible("item");
        } else {
            collectible = Collectible.getCollectible(itemEntData.getString("collectible-id"));
        }
        assert collectible != null;

        event.setCancelled(true);

        CollectMethod collectMethod = collectible.getCollectMethod();
        if (collectMethod == CollectMethod.SNEAK && !player.isSneaking()) {
            return;
        }

        if (collectMethod == CollectMethod.RIGHT_CLICK) { //TODO: won't work if we add more collect methods
            return;
        }

        boolean success = collectible.collect(event.getItem(), player);
    }


    @EventHandler
    public void disableShopDisplayDespawn(ItemDespawnEvent event) {
        if (ShopDisplay.isShopDisplay(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void disableCollectibleDespawn(ItemDespawnEvent event) {
        if (Collectible.isValidCollectible(event.getEntity())) {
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
