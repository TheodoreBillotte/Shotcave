package fr.theobosse.shotcave.event;

import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.tool.UIUtil;
import fr.theobosse.shotcave.ui.UIManager;
import fr.theobosse.shotcave.ui.menu.UIContext;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

public class InventoryEvent implements Listener {
    @EventHandler
    public void uiMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player))
            return;

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null)
            return;
        Inventory inventory = event.getInventory();
        UIContext canvas = UIManager.getContext(inventory);
        if (canvas == null)
            return;

//        DataContainer data = new DataContainer(clickedItem);
//        if (!data.getBoolean("ui-element", false))
//            return;

        event.setCancelled(true);
        Vector2i position = UIUtil.slotToPosition(event.getSlot());
        canvas.onClick(clickedItem, position);
    }

    @EventHandler
    public void onUIContextClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player))
            return;

        Inventory inventory = event.getInventory();
        UIContext context = UIManager.getContext(inventory);
        if (context == null)
            return;

        UIManager.removeContext(inventory);
    }

    @EventHandler
    public void inventoryWeaponMoveEvent(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player))
            return;
//        LoggerUtil.broadcast("inv event : " + event.getAction());
        int slot = event.getSlot();
        int hotbarSlot = event.getHotbarButton();
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);

        if (gamePlayer == null || gamePlayer.isGhost())
            return;
        if (player.getGameMode().equals(GameMode.CREATIVE))
            return;
        int maxWeapons = gamePlayer.getGame().getStructure().getMaxWeapons();

        // Actions to cancel
        InventoryAction action = event.getAction();
//        boolean isDroppingEmptySlot = UIUtil.isDropAction(action) && event.getCurrentItem().getType().equals(Material.GRAY_DYE);
//        boolean isHotbarAction = UIUtil.isHotbarAction(action) && (hotbarSlot >= maxWeapons || slot >= maxWeapons);
//        boolean isNonDropAction = (slot < maxWeapons) && (!UIUtil.isDropAction(action)) && !isHotbarAction;
        Material itemMaterial = event.getCurrentItem() == null ? null : event.getCurrentItem().getType();
        boolean isDroppingWeapon = UIUtil.isDropAction(action) && (slot < maxWeapons) && itemMaterial != Material.GRAY_DYE;
        boolean isWeaponSwap = UIUtil.isHotbarAction(action) && (0 <= hotbarSlot && hotbarSlot < maxWeapons && 0 <= slot && slot < maxWeapons);
//        boolean isPickupWeapon = UIUtil.isPickupAction(action) && (0 <= slot && slot < maxWeapons);
//        boolean isDropWeapon = UIUtil.isPlaceAction(action) && (0 <= slot && slot < maxWeapons);

        if (!(isDroppingWeapon || isWeaponSwap)) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
            event.setCancelled(true);
        }
    }
}
