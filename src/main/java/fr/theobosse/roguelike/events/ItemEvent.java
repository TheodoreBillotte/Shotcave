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
        if (!data.containsString("type"))
            return;

        boolean cancelEvent = switch (data.getString("type")) {
            case "shopdisplay" -> onShopDisplayInteract(item, player);
            case "collectible-entity" -> onCollectibleInteract(item, player);
            default -> false;
        };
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
        DebugUtil.broadcast("oppc 1");
        if (!(event.getEntity() instanceof Player player))
            return;
        DebugUtil.broadcast("oppc 2");

        // Check if player is not ghost
        GamePlayer gamePlayer = GameManager.getGamePlayer(player);
        DebugUtil.broadcast("oppc 3");
        if (gamePlayer != null && gamePlayer.isGhost()) {
            event.setCancelled(true);
        DebugUtil.broadcast("oppc 4");
            return;
        }
        DebugUtil.broadcast("oppc 5");

        // Check if player item is collectible
        ItemStack itemStack = event.getItem().getItemStack();
        DebugUtil.broadcast("oppc 6");
        DebugUtil.broadcast("oppc 7");

//        if (Armor.isArmor(itemStack) && !stackData.getBoolean("picked-up")){
//        DebugUtil.broadcast("oppc 8");
////            player.sendMessage("§aRare Drop : §e"+ itemStack.getItemMeta().getDisplayName());
//            stackData.setBoolean("picked-up", true);
//        DebugUtil.broadcast("oppc 9");
//        }

        DebugUtil.broadcast("oppc 10");
        Item item = event.getItem();
        DebugUtil.broadcast("oppc 11");
        DataManager itemEntData = new DataManager(item);
        DebugUtil.broadcast("oppc 12");
        // SCOTCH: faire une classe générique pour collectible qui regroupe
//        if (!Collectible.isValidCollectible(itemStack))
//            return;
        DebugUtil.broadcast("oppc 13");
        if (!itemEntData.containsString("type")) {
            DebugUtil.broadcast("oppc 14");
            return;
        }
        DebugUtil.broadcast("oppc 15");
        if (!itemEntData.getString("type").equals("collectible-entity")) {
            DebugUtil.broadcast("oppc 16");
            return;
        }

        DebugUtil.broadcast("oppc 17");
        // SCOTCH
        Collectible collectible;
        DebugUtil.broadcast("oppc 18");
        if (itemEntData.getString("collectible-id") == null) {
        DebugUtil.broadcast("oppc 19");
            collectible = Collectible.getCollectible("item");
        } else {
        DebugUtil.broadcast("oppc 20");
            collectible = Collectible.getCollectible(itemEntData.getString("collectible-id"));
        }
        DebugUtil.broadcast("oppc 21");
        assert collectible != null;

        DebugUtil.broadcast("oppc 22");
        event.setCancelled(true);

        CollectMethod collectMethod = collectible.getCollectMethod();
        DebugUtil.broadcast("oppc 23 " + collectible.getCollectMethod());
        if (collectMethod == CollectMethod.SNEAK && !player.isSneaking()) {
        DebugUtil.broadcast("oppc 24");
            return;
        }

        DebugUtil.broadcast("oppc 25");
        if (collectMethod == CollectMethod.RIGHT_CLICK) { //TODO: won't work if we add more collect methods
        DebugUtil.broadcast("oppc 26");
            return;
        }

        DebugUtil.broadcast("oppc 27");
        boolean success = collectible.collect(event.getItem(), player);
        DebugUtil.broadcast("oppc 28 " + success);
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
