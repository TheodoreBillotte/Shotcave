package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.MeleeWeapon;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.ActionUtil;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class WeaponEvent implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void shoot(PlayerInteractEvent event) {
        if (event.useInteractedBlock() == Event.Result.DENY && event.useItemInHand() == Event.Result.DENY) {
            return;
        }

        Action action = event.getAction();
        if (!action.equals(Action.RIGHT_CLICK_AIR) && !action.equals(Action.RIGHT_CLICK_BLOCK))
            return;

        Player player = event.getPlayer();
        Weapon weapon = Weapon.getWeapon(player);
        if (weapon == null)
            return;
        if (weapon instanceof Gun)
            Gun.shoot(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLeftClickMeleeWeapon(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (!ActionUtil.isLeftClick(action))
            return;

        Player player = event.getPlayer();
        Weapon weapon = Weapon.getWeapon(player);
        if (weapon == null)
            return;

        weapon.onMeleeAttack(player, null);
    }

    /**
     * Prevent weapons that are blocks from being placed in the world.
     * @param event The event about the placed block
     */
    @EventHandler
    public void onWeaponPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        DataManager data = new DataManager(item);
        if (data.contains("type", PersistentDataType.STRING)) {
            String type = data.get("type", PersistentDataType.STRING);
            if (type.equals("weapon"))
                event.setCancelled(true);
        }
    }

    @EventHandler
    public void limitWeaponSlots(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        // Check if player item is weapon
        ItemStack itemStack = event.getItem().getItemStack();
        if (! Weapon.isWeapon(itemStack))
            return;

        if (player.getInventory().getHeldItemSlot() >= 3) {
            event.setCancelled(true);
        }
        if (! player.getInventory().getItemInMainHand().getType().equals(Material.AIR)) {
            event.setCancelled(true);
        }
    }
}