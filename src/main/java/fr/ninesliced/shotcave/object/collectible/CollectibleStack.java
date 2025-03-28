package fr.ninesliced.shotcave.object.collectible;

import fr.ninesliced.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.api.object.collectible.CollectInfo;
import fr.ninesliced.shotcave.api.object.collectible.CollectMethod;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.tool.DataContainer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;

public abstract class CollectibleStack extends Collectible {
    public CollectibleStack(ConfigurationSection config) {
        super(config);
    }

    @Override
    public boolean collect(Item item, IGamePlayer player, CollectMethod method) {
        DataContainer itemData = new DataContainer(item);
        if (!CollectibleManager.getInstance().isValidCollectible(item))
            return false;

        CollectInfo collectInfo = this.giveItem(item, player, method);

        if (collectInfo != null) {
            // Call the event
            GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(player, this, collectInfo.amount());
            Bukkit.getPluginManager().callEvent(event);

            int totalItemAmount = getTotalItemAmount(item);
            if (collectInfo.amount() >= itemData.getInt("amount"))
                item.remove();
            else {
                item.remove();
                this.spawnItem(player.getGame(), item.getLocation(), totalItemAmount - collectInfo.amount());
            }
            return true;
        }
        return false;
    }
}
