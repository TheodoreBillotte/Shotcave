package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.SkullCreator;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import fr.theobosse.roguelike.ui.UIManager;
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
        super("ammo", Material.IRON_INGOT, true);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.get("ammo.label");
    }

    @Override
    public void onPickup(EntityPickupItemEvent event) {
        event.setCancelled(true);

        if (!(event.getEntity() instanceof Player player))
            return;
        if (!player.isSneaking())
            return;

        Item item = event.getItem();
        ItemStack itemStack = event.getItem().getItemStack();

        CollectInfo collectInfo = giveItem(itemStack, player);

        if (collectInfo != null) {
            if (itemStack.getAmount() <= 1)
                item.remove();
            else {
                itemStack.setAmount(itemStack.getAmount() - 1);
                item.setItemStack(itemStack);
            }
        }
    }

    @Override
    public CollectInfo giveItem(ItemStack itemStack, Player player) {
        // Check if player item is a valid weapon
        DataManager weaponDataManager = Weapon.getWeaponData(player);
        Weapon weapon = Weapon.getWeapon(player);
        if (weaponDataManager == null || weapon == null)
            return null;
        if (!(weapon instanceof Gun gun))
            return null;

        // Add ammo
        DataManager itemDataManager = new DataManager(itemStack);

        if (!Collectible.isValidCollectible(itemStack, "ammo")) return null;
        if (!weaponDataManager.containsInt("ammo")) return null;

        int weaponAmmo = weaponDataManager.getInt("ammo");
        if (weaponAmmo == gun.getMaxAmmo()) return null;

        // Collect item
        int collectedAmount = (int) Math.ceil(gun.getMaxAmmo() * ((double) itemDataManager.getInt("amount") / 100));
        if (weaponAmmo + collectedAmount > gun.getMaxAmmo()) {
            collectedAmount = gun.getMaxAmmo() - weaponAmmo;
        }

        weaponDataManager.add("ammo", collectedAmount);
        weaponDataManager.setDouble("last-collected-ammo-time", System.currentTimeMillis());
        weaponDataManager.setInt("last-collected-ammo-amount", collectedAmount);
        UIManager.newNotification(player, Text.format("ammo.collected-notif", collectedAmount));

        gun.update(player.getInventory().getItemInMainHand());

        // Particles & Sound
        Location playerLocation = player.getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, playerLocation, 10);
        player.getWorld().playSound(playerLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        player.getWorld().playSound(playerLocation, Sound.ITEM_ARMOR_EQUIP_IRON, 1.0f, 1.0f);

        // Spawn floating text
        spawnFloatingText(player, "ammo.collected-popup", collectedAmount, playerLocation);

        return new CollectInfo(collectedAmount);
    }


//    @Override
//    public ItemStack getItemStack() {
//        return SkullCreator.itemFromUrl("http://textures.minecraft.net/texture/601018c11df6c3de73ca99cd181fcb5ae09a7d0af73cb5c10f9e6831433751e");
//    }
}
