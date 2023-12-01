package fr.theobosse.shotcave.object.collectible;

import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerRegenerateEvent;
import fr.theobosse.shotcave.api.object.collectible.CollectInfo;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.tool.EntityUtil;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

public class Health extends CollectibleStack {

    public Health() {
        super("health", Material.APPLE, CollectMethod.SNEAK_OR_CLICK);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.format("health.label", amount);
    }

    @Override
    public CollectInfo giveItem(Item item, Player player) {
        if (!CollectibleManager.isValidCollectible(item, "health"))
            return null;

        double maxHealth = EntityUtil.getMaxHeath(player);
        int collectedHealth = this.getPickupAmount(item, (int) Math.round(player.getHealth()), (int) maxHealth);
        if (collectedHealth == 0)
            return null;

        // Call the player heal event
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
        GamePlayerRegenerateEvent event = new GamePlayerRegenerateEvent(gamePlayer, this, collectedHealth);
        Bukkit.getPluginManager().callEvent(event);

        GameMath math = new GameMath();

        // Update the player health
        player.setHealth(math.clamp(player.getHealth() + collectedHealth, 0.0, maxHealth));
        UIManager.newNotification(player, Text.format("health.collected-notif", collectedHealth));

        // Particles & Sound
        playEffects(player, "health.collected-popup", collectedHealth, Sound.ENTITY_GENERIC_EAT);

        return new CollectInfo(collectedHealth);
    }
}
