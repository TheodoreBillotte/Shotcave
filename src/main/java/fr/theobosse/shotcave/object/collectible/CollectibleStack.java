package fr.theobosse.shotcave.object.collectible;

import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.api.object.collectible.CollectInfo;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

public abstract class CollectibleStack extends Collectible {
    protected CollectibleStack(String collectibleId, Material material, CollectMethod collectMethod) {
        super(collectibleId, material, collectMethod);
    }

    @Override
    public boolean collect(Item item, Player player) {
        DataContainer itemData = new DataContainer(item);
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);

        if (!CollectibleManager.isValidCollectible(item) || gamePlayer == null) {
            return false;
        }

        CollectInfo collectInfo = this.giveItem(item, player);

        if (collectInfo != null) {
            // Call the event
            GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(gamePlayer, this, collectInfo.amount());
            Bukkit.getPluginManager().callEvent(event);

            int totalItemAmount = getTotalItemAmount(item);
            if (collectInfo.amount() >= itemData.getInt("amount"))
                item.remove();
            else {
                item.remove();
                this.spawnItem(gamePlayer.getGame(), item.getLocation(), totalItemAmount - collectInfo.amount());
            }
            return true;
        }
        return false;
    }
}
