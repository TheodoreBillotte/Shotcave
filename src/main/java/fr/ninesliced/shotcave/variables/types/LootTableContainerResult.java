package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.game.loot.LootTableManager;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class LootTableContainerResult {
    private final StringResult rawValue;

    public LootTableContainerResult(ConfigurationSection section, String key, String defaultLootId) {
        this.rawValue = new StringResult(section, key, defaultLootId);
    }

    public ILootTableContainer get(VariablesPackage variablesPackage) {
        String result = rawValue.get(variablesPackage);
        if (result == null)
            return null;
        return LootTableManager.getLootEntry(result);
    }
}
