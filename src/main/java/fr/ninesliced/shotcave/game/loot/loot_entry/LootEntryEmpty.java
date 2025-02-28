package fr.ninesliced.shotcave.game.loot.loot_entry;

import fr.ninesliced.shotcave.api.game.IGame;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class LootEntryEmpty extends LootEntry {
    public LootEntryEmpty(ConfigurationSection config) {
        super(config);
    }

    @Override
    public ItemStack getItemStack(IGame game) {
        return new ItemStack(Material.AIR);
    }
}
