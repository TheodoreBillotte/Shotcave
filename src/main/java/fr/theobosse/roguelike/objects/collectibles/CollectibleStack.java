package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;

public abstract class CollectibleStack extends Collectible {
    protected CollectibleStack(String collectibleId, Material material, CollectMethod collectMethod) {
        super(collectibleId, material, collectMethod);
    }

    @Override
    public void onPickup(Item item, Player player) {
        ItemStack itemStack = item.getItemStack();
        DataManager itemDataManager = new DataManager(itemStack);
        if (!Collectible.isValidCollectible(itemStack)) {
            return;
        }

        CollectInfo collectInfo = this.giveItem(itemStack, player);

        DataManager itemData = new DataManager(itemStack); // TODO: make a generic onPickup function to simplify the code
        if (collectInfo != null) {
            int totalItemAmount = getTotalItemAmount(itemStack);
            if (collectInfo.amount() >= itemData.getInt("amount"))
                item.remove();
            else {
                item.remove();
                this.spawnItem(item.getLocation(), totalItemAmount - collectInfo.amount());
            }
        }
    }
}
