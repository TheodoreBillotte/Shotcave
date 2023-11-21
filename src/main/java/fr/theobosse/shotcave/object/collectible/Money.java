package fr.theobosse.shotcave.object.collectible;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.api.objects.collectibles.CollectInfo;
import fr.theobosse.shotcave.api.objects.collectibles.CollectMethod;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.UIManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class Money extends CollectibleStack {

    public Money() {
        super("money", Material.EMERALD, CollectMethod.INSTANT);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.format("money.label", amount);
    }

    @Override
    public CollectInfo giveItem(Item item, Player player) {
        DataContainer itemDataContainer = new DataContainer(item);

        if (!CollectibleManager.isValidCollectible(item, "money"))
            return null;

        IGame game = ShotcaveGameManager.getGameStatic(player);
        if (game == null)
            return null;

        // Collect item
        int collectedAmount = itemDataContainer.getInt("amount");
        game.addMoney(collectedAmount);
        UIManager.newNotification(player, Text.format("money.collected-notif", collectedAmount));

        // Particles & Sound
        Location playerLocation = player.getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, playerLocation, 10);
        player.getWorld().playSound(playerLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        player.getWorld().playSound(playerLocation, Sound.ITEM_ARMOR_EQUIP_CHAIN, 1.0f, 1.0f);

        spawnFloatingText(player, "money.collected-popup", collectedAmount, playerLocation);

        return new CollectInfo(collectedAmount);
    }
}
