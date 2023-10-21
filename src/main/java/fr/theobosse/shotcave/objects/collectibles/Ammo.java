package fr.theobosse.shotcave.objects.collectibles;

import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.api.objects.collectibles.CollectInfo;
import fr.theobosse.shotcave.api.objects.collectibles.CollectMethod;
import fr.theobosse.shotcave.tools.GameManager;
import fr.theobosse.shotcave.objects.weapons.Gun;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.api.manager.DataContainer;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.UIManager;
import org.bukkit.*;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class Ammo extends Collectible {

    public Ammo() {
        super("ammo", Material.IRON_INGOT, CollectMethod.SNEAK);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.get("ammo.label");
    }

    @Override
    public boolean collect(Item item, Player player) {
        ItemStack itemStack = item.getItemStack();
        Weapon weapon = WeaponConfigManager.getWeapon(player);
        IGamePlayer gamePlayer = GameManager.getGamePlayer(player);

        // Prevent guns with full ammo from being picked up
        if (weapon instanceof Gun && Gun.getAmmo(player) == ((Gun) weapon).getMaxAmmo()) {
            UIManager.newNotification(player, Text.get("game.ammo-full"));
            return false;
        }

        CollectInfo collectInfo = giveItem(item, player);

        if (collectInfo != null) {
            // Call the event
            GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(gamePlayer, this, collectInfo.amount());
            Bukkit.getPluginManager().callEvent(event);

            if (itemStack.getAmount() <= 1)
                item.remove();
            else {
                itemStack.setAmount(itemStack.getAmount() - 1);
                item.setItemStack(itemStack);
            }
            return true;
        }
        return false;
    }

    @Override
    public CollectInfo giveItem(Item item, Player player) {
        // Check if player item is a valid weapon
        DataContainer weaponDataContainer = WeaponConfigManager.getWeaponData(player);
        Weapon weapon = WeaponConfigManager.getWeapon(player);
        if (weaponDataContainer == null || weapon == null)
            return null;
        if (!(weapon instanceof Gun gun))
            return null;

        // Add ammo
        DataContainer itemDataContainer = new DataContainer(item);

        if (!Collectible.isValidCollectible(item, "ammo")) return null;
        if (!weaponDataContainer.containsInt("ammo")) return null;

        int weaponAmmo = weaponDataContainer.getInt("ammo");
        if (weaponAmmo == gun.getMaxAmmo()) return null;

        // Collect item
        int collectedAmount = (int) Math.ceil(gun.getMaxAmmo() * ((double) itemDataContainer.getInt("amount") / 100));
        if (weaponAmmo + collectedAmount > gun.getMaxAmmo()) {
            collectedAmount = gun.getMaxAmmo() - weaponAmmo;
        }

        weaponDataContainer.add("ammo", collectedAmount);
        weaponDataContainer.setDouble("last-collected-ammo-time", System.currentTimeMillis());
        weaponDataContainer.setInt("last-collected-ammo-amount", collectedAmount);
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
