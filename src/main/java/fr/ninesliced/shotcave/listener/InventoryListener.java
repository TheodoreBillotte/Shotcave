package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.UIUtil;
import fr.ninesliced.shotcave.ui.UIManager;
import fr.ninesliced.shotcave.ui.element.UIContext;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

public class InventoryListener implements Listener {
    @EventHandler
    public void uiMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player))
            return;
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer != null && gamePlayer.isGhost()) {
            event.setCancelled(true);
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null)
            return;
        Inventory inventory = event.getInventory();
        UIContext canvas = UIManager.getContext(inventory);
        if (canvas == null)
            return;

        DataContainer data = new DataContainer(clickedItem);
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
    public void inventoryClickEvent(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player))
            return;
        int slot = event.getSlot();
        int hotbarSlot = event.getHotbarButton();
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);

        if (gamePlayer == null)
            return;
        if (gamePlayer.isGhost()) {
            event.setCancelled(true);
            return;
        }
        if (player.getGameMode().equals(GameMode.CREATIVE))
            return;
        int maxWeapons = gamePlayer.getGame().getStructure().getMaxWeapons();
        int keySlot = gamePlayer.getGame().getStructure().getKeySlot();

        // Actions to cancel
        InventoryAction action = event.getAction();
        Material itemMaterial = event.getCurrentItem() == null ? null : event.getCurrentItem().getType();
        boolean isSlotTypeHotbar = event.getSlotType().equals(InventoryType.SlotType.QUICKBAR);

        boolean isDroppingWeapon = UIUtil.isDropAction(action) && isSlotTypeHotbar && (slot < maxWeapons);
        boolean isDroppingKey = UIUtil.isDropAction(action) && isSlotTypeHotbar && (slot == keySlot);
        boolean isDroppingArmor = UIUtil.isDropAction(action) && (36 <= slot && slot <= 39);
        boolean isWeaponSwap = UIUtil.isHotbarAction(action) && isSlotTypeHotbar && (0 <= hotbarSlot && hotbarSlot < maxWeapons) && (0 <= slot && slot < maxWeapons);

//        boolean isPickupWeapon = UIUtil.isPickupAction(action) && (0 <= slot && slot < maxWeapons);
//        boolean isDropWeapon = UIUtil.isPlaceAction(action) && (0 <= slot && slot < maxWeapons);

        boolean allowed = (isDroppingWeapon || isDroppingKey || isDroppingArmor || isWeaponSwap);
        if (!allowed) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
            event.setCancelled(true);
        }
    }
}
