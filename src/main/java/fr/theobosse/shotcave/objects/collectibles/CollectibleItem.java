package fr.theobosse.shotcave.objects.collectibles;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.api.objects.collectibles.CollectInfo;
import fr.theobosse.shotcave.api.objects.collectibles.CollectMethod;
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
        super("item", Material.BARRIER, CollectMethod.INSTANT);
    }

    @Override
    public String getDroppedName(int amount) {
        return null;
    }

    @Override
    public boolean collect(Item item, Player player) {
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);

        CollectInfo collectInfo = this.giveItem(item, player);
        if (collectInfo != null) {
            // Call the event
            GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(gamePlayer, this, collectInfo.amount());
            Bukkit.getPluginManager().callEvent(event);

            item.remove();
            return true;
        }
        return false;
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
