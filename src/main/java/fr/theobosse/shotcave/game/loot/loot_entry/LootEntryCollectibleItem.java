package fr.theobosse.shotcave.game.loot.loot_entry;

import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.tool.ItemBuilder;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public class LootEntryCollectibleItem extends LootEntryCollectible {

    private final ItemBuilder itemBuilder;

    public LootEntryCollectibleItem(ConfigurationSection config) {
        super(config, "item");

        this.itemBuilder = new ItemBuilder(config);
    }

    public ItemStack getItemStack() {
        int amount = getRandomAmount();
        return this.itemBuilder.setQuantity(amount).getItem();
    }

    public ArrayList<Item> dropItems(Location location, boolean showNameTags) {
        ArrayList<Item> drops = new ArrayList<>();
        ItemStack itemStack = getItemStack();
        drops.add(CollectibleManager.dropCollectibleItem(location, itemStack, showNameTags));
        return drops;
    }
}
