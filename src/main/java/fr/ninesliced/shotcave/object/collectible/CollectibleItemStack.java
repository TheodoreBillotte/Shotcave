package fr.ninesliced.shotcave.object.collectible;

import fr.ninesliced.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.ninesliced.shotcave.api.object.collectible.CollectInfo;
import fr.ninesliced.shotcave.api.object.collectible.CollectMethod;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;

public class CollectibleItemStack extends Collectible {
    public CollectibleItemStack(ConfigurationSection config) {
        super(config);
    }

    @Override
    public String getDroppedName(int amount) {
        return null;
    }

    @Override
    public boolean collect(Item item, IGamePlayer player, CollectMethod method) {
        if (player == null)
            return false;

        // Call the event
        GamePlayerPickUpCollectibleEvent event = new GamePlayerPickUpCollectibleEvent(player, this, item.getItemStack().getAmount());
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled())
            return false;

        CollectInfo collectInfo = this.giveItem(item, player, method);
        if (collectInfo == null)
            return false;

        playEffects(player.getPlayer(), null, 0, null);
        item.remove();
        return true;
    }

    @Override
    public CollectInfo giveItem(Item item, IGamePlayer player, CollectMethod method) {
        boolean success = player.giveItem(item.getItemStack());
        if (!success)
            return null;

        return new CollectInfo(item.getItemStack().getAmount()); // TODO: adapt number collected
    }
}
