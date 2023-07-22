package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.game.Ammo;
import fr.theobosse.roguelike.game.weapons.Gun;
import fr.theobosse.roguelike.game.weapons.Weapon;
import fr.theobosse.roguelike.gui.DisplayText;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

public class AmmoEvent implements Listener {
    @EventHandler
    public void onPlayerPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;

        Player player = (Player) event.getEntity();

        // Check if player item is ammo
        ItemStack itemStack = event.getItem().getItemStack();
        DataManager ammoDataManager = new DataManager(itemStack);
        if (! ammoDataManager.contains("type", PersistentDataType.STRING)) {
            return;
        }
        if (! ammoDataManager.get("type", PersistentDataType.STRING).equals("ammo")) {
            return;
        }
        event.setCancelled(true);

        // Check if player item is weapon
        DataManager weaponDataManager = Weapon.getWeaponData(player);
        Weapon weapon = Weapon.getWeapon(player);
        if (weaponDataManager == null)
            return;

        // Check if weapon exists and is gun
        if (weapon == null)
            return;
        if (!(weapon instanceof Gun))
            return;
        Gun gun = (Gun) weapon;

        // Add ammo
        int stackSize = itemStack.getAmount();
        int ammoPerItem =  ammoDataManager.get("amount", PersistentDataType.INTEGER);
        int collectAmmoAmount = ammoPerItem * stackSize;

        int playerAmmo = weaponDataManager.get("ammo", PersistentDataType.INTEGER);
        int playerMaxAmmo = gun.getMaxAmmo();
        int missingAmmo = playerMaxAmmo - playerAmmo;
        int collectedAmount = 0;

        // Add just the right amount of ammo
        if (missingAmmo <= 0) return;
        if (missingAmmo >= collectAmmoAmount) {
            collectedAmount = collectAmmoAmount;
            weaponDataManager.add("ammo", collectAmmoAmount);
            event.getItem().remove();
        } else {
            collectedAmount = missingAmmo;
            int numItemsToCollect = missingAmmo / ammoPerItem;
            weaponDataManager.set("ammo", PersistentDataType.INTEGER, playerMaxAmmo);
            if (itemStack.getAmount() - numItemsToCollect - 1 == 0) {
                event.getItem().remove();
            } else {
                itemStack.setAmount(itemStack.getAmount() - numItemsToCollect - 1);
            }
            Location itemLocation = event.getItem().getLocation();
            Ammo.spawnItem(itemLocation, ammoPerItem - (missingAmmo - numItemsToCollect * ammoPerItem));
        }

        // Particles
        Location itemLocation = event.getItem().getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, itemLocation, 10);
        player.getWorld().playSound(itemLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);

        Vector playerDirection = player.getLocation().getDirection();
        Vector forward = new Vector(playerDirection.getX(), 0, playerDirection.getZ());
        forward.normalize().multiply(1.5);
        DisplayText.spawnFloatingText(itemLocation.clone().add(forward), "§6+" + collectedAmount + "§l ⛄", 0.0, 30);
    }
}
