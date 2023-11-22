package fr.theobosse.shotcave.game.loot.loot_entry;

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
