package fr.theobosse.shotcave.loot.loot_entries;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class LootEntryEmpty extends LootEntry {
    public LootEntryEmpty(ConfigurationSection config) {
        super(config);
    }

    public ItemStack getItemStack() {
        return new ItemStack(Material.AIR);
    }
}
