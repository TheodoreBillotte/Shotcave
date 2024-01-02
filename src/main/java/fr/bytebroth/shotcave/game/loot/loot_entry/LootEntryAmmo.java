package fr.bytebroth.shotcave.game.loot.loot_entry;

import org.bukkit.configuration.ConfigurationSection;

public class LootEntryAmmo extends LootEntryCollectible {
    public LootEntryAmmo(ConfigurationSection config) {
        super(config, "ammo");
    }
}
