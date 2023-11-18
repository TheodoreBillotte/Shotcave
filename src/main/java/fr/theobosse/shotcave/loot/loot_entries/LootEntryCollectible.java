package fr.theobosse.shotcave.loot.loot_entries;

import fr.theobosse.shotcave.objects.collectibles.Collectible;
import fr.theobosse.shotcave.objects.collectibles.CollectibleManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

abstract class LootEntryCollectible extends LootEntry {
    private final Collectible collectible;

    public LootEntryCollectible(ConfigurationSection config, String collectibleId) {
        super(config);

        assert CollectibleManager.collectibles.containsKey(collectibleId);
        this.collectible = CollectibleManager.collectibles.get(collectibleId);
    }

    public ItemStack getItemStack() {
        int amount = this.getRandomAmount();
        return this.collectible.getItemStack(amount);
    }

    @Override
    public ArrayList<Item> dropItems(Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        drops.add(
                this.collectible.dropItem(location, this.getRandomAmount(), showNametags)
        );
        return drops;
    }
}
