package fr.theobosse.shotcave.object.collectible;

import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.collectible.CollectInfo;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.weapon.Gun;
import fr.theobosse.shotcave.tool.DataContainer;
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
        super("ammo", Material.IRON_INGOT, CollectMethod.SNEAK_OR_CLICK);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.get("ammo.label");
    }

    @Override
    public boolean collect(Item item, Player player) {
        ItemStack itemStack = item.getItemStack();
        IWeapon weapon = WeaponConfigManager.getWeaponStatic(player);
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);

        if (!CollectibleManager.isValidCollectible(item) || gamePlayer == null) {
            return false;
        }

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
        IDataContainer weaponDataContainer = WeaponConfigManager.getWeaponDataStatic(player);
        IWeapon weapon = WeaponConfigManager.getWeaponStatic(player);
        if (weaponDataContainer == null || weapon == null)
            return null;
        if (!(weapon instanceof Gun gun))
            return null;

        // Add ammo
        DataContainer itemDataContainer = new DataContainer(item);

        if (!CollectibleManager.isValidCollectible(item, "ammo")) return null;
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
}
