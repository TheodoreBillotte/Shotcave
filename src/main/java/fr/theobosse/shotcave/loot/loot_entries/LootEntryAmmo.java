package fr.theobosse.shotcave.loot.loot_entries;

import org.bukkit.configuration.ConfigurationSection;

public class LootEntryAmmo extends LootEntryCollectible {
    public LootEntryAmmo(ConfigurationSection config) {
        super(config, "ammo");
    }
}
