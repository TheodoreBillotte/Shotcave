package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.SkullCreator;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.joml.Vector3d;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class Ammo extends Collectible {

    public Ammo() {
        super("ammo", Material.IRON_NUGGET, true);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.get("ammo.collectible-label");
    }

    @Override
    public void onPickup(EntityPickupItemEvent event) {
        event.setCancelled(true);
        if (!(event.getEntity() instanceof Player player))
            return;
        if (!player.isSneaking())
            return;

        // Check if player item is a valid weapon
        DataManager weaponDataManager = Weapon.getWeaponData(player);
        Weapon weapon = Weapon.getWeapon(player);
        if (weaponDataManager == null || weapon == null)
            return;
        if (!(weapon instanceof Gun gun))
            return;

        // Add ammo
        Item item = event.getItem();
        ItemStack itemStack = event.getItem().getItemStack();
        DataManager itemDataManager = new DataManager(itemStack);

        if (!Collectible.isValidCollectible(itemStack, "ammo")) return;
        if (!weaponDataManager.containsInt("ammo")) return;

        int weaponAmmo = weaponDataManager.getInt("ammo");
        if (weaponAmmo == gun.getMaxAmmo()) return;

        // Collect item
        itemStack.setAmount(itemStack.getAmount() - 1);
        if (itemStack.getAmount() <= 0)
            item.remove();
        int collectedAmount = (int) Math.ceil(gun.getMaxAmmo() * ((double) itemDataManager.getInt("amount") / 100));
        if (weaponAmmo + collectedAmount > gun.getMaxAmmo()) {
            collectedAmount = gun.getMaxAmmo() - weaponAmmo;
        }

        weaponDataManager.add("ammo", collectedAmount);
        weaponDataManager.setDouble("last-collected-ammo-time", System.currentTimeMillis());
        weaponDataManager.setInt("last-collected-ammo-amount", collectedAmount);

        gun.update(player.getInventory().getItemInMainHand());

        // Particles & Sound
        Location itemLocation = event.getItem().getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, itemLocation, 10);
        player.getWorld().playSound(itemLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        player.getWorld().playSound(itemLocation, Sound.ITEM_ARMOR_EQUIP_IRON, 1.0f, 1.0f);

        // Spawn floating text
        spawnFloatingText(player, "ammo.collected-popup", collectedAmount, itemLocation);
    }

    @Override
    public Item dropItem(Location location, int amount) {
        Item item = super.dropItem(location, amount);

        DisplayText.spawnFollowingText(item, new Vector3d(0, .2, 0), Text.format("ui.prompt-sneak-collect"));
        return item;
    }


    @Override
    public ItemStack getItemStack() {
        return SkullCreator.itemFromUrl("http://textures.minecraft.net/texture/601018c11df6c3de73ca99cd181fcb5ae09a7d0af73cb5c10f9e6831433751e");
    }
}
