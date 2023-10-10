package fr.theobosse.shotcave.loot.loot_entries;

import org.bukkit.configuration.ConfigurationSection;

public class LootEntryHealth extends LootEntryCollectible {
    public LootEntryHealth(ConfigurationSection config) {
        super(config, "health");
    }
}
