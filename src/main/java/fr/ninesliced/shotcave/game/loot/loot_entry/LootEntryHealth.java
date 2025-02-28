package fr.ninesliced.shotcave.game.loot.loot_entry;

import org.bukkit.configuration.ConfigurationSection;

public class LootEntryHealth extends LootEntryCollectible {
    public LootEntryHealth(ConfigurationSection config) {
        super(config, "health");
    }
}
