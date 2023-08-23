package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.ui.DisplayText;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;


/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class AmmoStack extends Collectible {

    public AmmoStack() {
        super("ammo", Material.IRON_NUGGET);
    }

    @Override
    public String getDroppedName(int amount) {
        return "§6" + amount + " ⛄";
    }

    @Override
    public void onPickup(EntityPickupItemEvent event) {
        event.setCancelled(true);

        Player player = (Player) event.getEntity();

        // Check if player item is weapon
        DataManager weaponDataManager = Weapon.getWeaponData(player);
        Weapon weapon = Weapon.getWeapon(player);
        if (weaponDataManager == null)
            return;

        // Check if weapon exists and is a gun
        if (weapon == null)
            return;
        if (!(weapon instanceof Gun gun))
            return;

        // Add ammo
        ItemStack itemStack = event.getItem().getItemStack();
        if (!Collectible.isValidCollectible(itemStack, "ammo"))
            return;
        DataManager ammoDataManager = new DataManager(itemStack);

        // Collect item
        int collectedAmount = this.pickupItem(event.getItem(), weaponDataManager.getInt("ammo"), gun.getMaxAmmo());
        if (collectedAmount == 0)
            return;
        weaponDataManager.add("ammo", collectedAmount);
        weaponDataManager.setDouble("last-collected-ammo-time", System.currentTimeMillis());
        weaponDataManager.setInt("last-collected-ammo-amount", collectedAmount);

        // Particles & Sound
        Location itemLocation = event.getItem().getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, itemLocation, 10);
        player.getWorld().playSound(itemLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        player.getWorld().playSound(itemLocation, Sound.ITEM_ARMOR_EQUIP_IRON, 1.0f, 1.0f);

        // Spawn floating text
        Vector playerDirection = player.getLocation().getDirection();
        Vector forward = new Vector(playerDirection.getX(), 0, playerDirection.getZ());
        forward.normalize().multiply(1.5);
        DisplayText.spawnFloatingText(itemLocation.clone().add(forward), "§6+" + collectedAmount + " ⛄", 0.0, 30);
    }
}
