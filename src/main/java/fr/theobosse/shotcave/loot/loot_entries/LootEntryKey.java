package fr.theobosse.shotcave.loot.loot_entries;

import org.bukkit.configuration.ConfigurationSection;

public class LootEntryKey extends LootEntryCollectible {
    public LootEntryKey(ConfigurationSection config) {
        super(config, "key");
    }
}
