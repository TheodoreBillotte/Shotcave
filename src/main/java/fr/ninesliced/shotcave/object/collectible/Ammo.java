package fr.ninesliced.shotcave.object.collectible;

import fr.ninesliced.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.api.object.collectible.CollectInfo;
import fr.ninesliced.shotcave.api.object.collectible.CollectMethod;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class Ammo extends Collectible {
    public Ammo(ConfigurationSection config) {
        super(config);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.get("ammo.label");
    }

    @Override
    public boolean collect(Item item, IGamePlayer player, CollectMethod method) {
        ItemStack itemStack = item.getItemStack();
        IWeaponObject weapon = WeaponConfigManager.getInstance().getWeapon(player);

        if (!CollectibleManager.getInstance().isValidCollectible(item)) {
            return false;
        }

        // Prevent guns with full ammo from being picked up
        if (weapon instanceof IGunObject gun && gun.getAmmo() == gun.getMaxAmmo()) {
            UIManager.newNotification(player.getPlayer(), Text.get("game.ammo-full"));
            return false;
        }

        CollectInfo collectInfo = giveItem(item, player, method);

        if (collectInfo != null) {
            // Call the event
            GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(player, this, collectInfo.amount());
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
    public CollectInfo giveItem(Item item, IGamePlayer gamePlayer, CollectMethod method) {
        Player player = gamePlayer.getPlayer();
        if (player == null)
            return null;

        // Check if player item is a valid weapon
        IWeaponObject weapon = WeaponConfigManager.getInstance().getWeapon(gamePlayer);
        if (!(weapon instanceof IGunObject gun))
            return null;

        // Add ammo
        DataContainer itemDataContainer = new DataContainer(item);

        if (!CollectibleManager.getInstance().isValidCollectible(item, "ammo"))
            return null;

        if (gun.getAmmo() == gun.getMaxAmmo())
            return null;

        // Collect item
        int collectedAmount = (int) Math.ceil(gun.getMaxAmmo() * ((double) itemDataContainer.getInt("amount") / 100));
        if (gun.getAmmo() + collectedAmount > gun.getMaxAmmo()) {
            collectedAmount = gun.getMaxAmmo() - gun.getAmmo();
        }

        gun.setAmmo(gun.getAmmo() + collectedAmount);
        gun.setLastCollectedTime(System.currentTimeMillis());
        gun.setLastCollectedAmount(collectedAmount);

        gun.update();

        // Particles & Sound
        UIManager.newNotification(player, Text.format("ammo.collected-notif", collectedAmount));
        playEffects(player.getPlayer(), "ammo.collected-popup", collectedAmount, Sound.ITEM_ARMOR_EQUIP_IRON);

//        Location playerLocation = player.getLocation();
//        player.getWorld().spawnParticle(Particle.CRIT, playerLocation, 10);
//        player.getWorld().playSound(playerLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
//        player.getWorld().playSound(playerLocation, Sound.ITEM_ARMOR_EQUIP_IRON, 1.0f, 1.0f);
//
//        // Spawn floating text
//        spawnFloatingText(player, "ammo.collected-popup", collectedAmount, playerLocation);

        return new CollectInfo(collectedAmount);
    }
}
