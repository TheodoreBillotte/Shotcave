package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;

public abstract class CollectibleStack extends Collectible {
    protected CollectibleStack(String collectibleId, Material material, CollectMethod collectMethod) {
        super(collectibleId, material, collectMethod);
    }

    @Override
    public boolean collect(Item item, Player player) {
        DataManager itemData = new DataManager(item);
        if (!Collectible.isValidCollectible(item)) {
            return false;
        }

        CollectInfo collectInfo = this.giveItem(item, player);

        if (collectInfo != null) {
            int totalItemAmount = getTotalItemAmount(item);
            if (collectInfo.amount() >= itemData.getInt("amount"))
                item.remove();
            else {
                item.remove();
                this.spawnItem(item.getLocation(), totalItemAmount - collectInfo.amount());
            }
            return true;
        }
        return false;
    }
}
