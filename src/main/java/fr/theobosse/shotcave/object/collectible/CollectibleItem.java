package fr.theobosse.shotcave.object.collectible;

import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.api.object.collectible.CollectInfo;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class CollectibleItem extends Collectible {
    public CollectibleItem(String collectibleId, Material material, CollectMethod collectMethod) {
        super(collectibleId, material, collectMethod);
    }
    public CollectibleItem() {
        super("item", Material.BARRIER, CollectMethod.SNEAK_OR_CLICK);
    }

    @Override
    public String getDroppedName(int amount) {
        return null;
    }

    @Override
    public boolean collect(Item item, Player player) {
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);

        // Call the event
        GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(gamePlayer, this, item.getItemStack().getAmount());
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled())
            return false;

        CollectInfo collectInfo = this.giveItem(item, player);
        if (collectInfo == null)
            return false;
        item.remove();
        return true;
    }

    @Override
    public CollectInfo giveItem(Item item, Player player) {
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
        if (gamePlayer == null) {
            player.getInventory().addItem(item.getItemStack());
        } else {
            boolean success = gamePlayer.giveItem(item.getItemStack());
            if (!success)
                return null;
        }

        return new CollectInfo(item.getItemStack().getAmount()); // TODO: adapt number collected
    }
}
