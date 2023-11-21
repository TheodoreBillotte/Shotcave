package fr.theobosse.shotcave.loot.loot_entry;

import org.bukkit.configuration.ConfigurationSection;

public class LootEntryKey extends LootEntryCollectible {
    public LootEntryKey(ConfigurationSection config) {
        super(config, "key");
    }
}
