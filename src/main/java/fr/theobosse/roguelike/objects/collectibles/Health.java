package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameMath;
import fr.theobosse.roguelike.tools.EntityUtil;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.*;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import javax.xml.crypto.Data;

public class Health extends CollectibleStack {

    public Health() {
        super("health", Material.APPLE, CollectMethod.RIGHT_CLICK);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.format("health.label", amount);
    }

    @Override
    public CollectInfo giveItem(ItemStack itemStack, Player player) {
        if (!Collectible.isValidCollectible(itemStack, "health"))
            return null;

        DataManager itemDataManager = new DataManager(itemStack);

        int amount = itemDataManager.getInt("amount");

        double maxHealth = EntityUtil.getMaxHeath(player);
        int collectedHealth = this.getPickupAmount(itemStack, (int) Math.round(player.getHealth()), (int) maxHealth);
        if (collectedHealth == 0)
            return null;
        player.setHealth(GameMath.clamp(player.getHealth() + collectedHealth, 0.0, maxHealth));
        UIManager.newNotification(player, Text.format("health.collected-notif", collectedHealth));

        // Particles & Sound
        playEffects(player, "health.collected-popup", collectedHealth, Sound.ENTITY_GENERIC_EAT);

        return new CollectInfo(collectedHealth);
    }

}
