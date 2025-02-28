package fr.ninesliced.shotcave.game.loot.loot_entry;

import org.bukkit.configuration.ConfigurationSection;

public class LootEntryMoney extends LootEntryCollectible {
    public LootEntryMoney(ConfigurationSection config) {
        super(config, "money");
    }
}
