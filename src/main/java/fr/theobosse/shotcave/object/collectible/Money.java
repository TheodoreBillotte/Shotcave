package fr.theobosse.shotcave.object.collectible;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.api.object.collectible.CollectInfo;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.UIManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class Money extends CollectibleStack {
    public Money(ConfigurationSection config) {
        super(config);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.format("money.label", amount);
    }

    @Override
    public CollectInfo giveItem(Item item, IGamePlayer gamePlayer, CollectMethod method) {
        Player player = gamePlayer.getPlayer();
        if (!CollectibleManager.isValidCollectible(item, "money") || player == null)
            return null;

        IGame game = gamePlayer.getGame();

        // Collect item
        int collectedAmount = getAmount(item);//itemDataContainer.getInt("amount");
        game.addMoney(collectedAmount);

        // Particles & Sound
        Location playerLocation = player.getLocation();
        UIManager.newNotification(player, Text.format("money.collected-notif", collectedAmount));
        player.getWorld().playSound(playerLocation, Sound.ITEM_ARMOR_EQUIP_CHAIN, 1.0f, 1.0f);
        playEffects(player, "money.collected-popup", collectedAmount, Sound.ENTITY_ITEM_PICKUP);

        return new CollectInfo(collectedAmount);
    }
}
