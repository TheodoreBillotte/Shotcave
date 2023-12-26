package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.loots.ILootTableContainer;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.game.loot.LootTableManager;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.LootTableContainerResult;
import fr.theobosse.shotcave.variables.types.StringResult;
import org.bukkit.configuration.ConfigurationSection;

public class DropEntityModule extends GameEntityModule {
    private LootTableContainerResult lootID;

    public DropEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.lootID = section.getLootTableContainer("drop");
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        ILootTableContainer lootEntry = lootID.get(variablesPackage);
        if (lootEntry == null)
            return;
        lootEntry.dropRandomItems(event.getGame(), event.getGameEntity().getEntity().getLocation());
    }
}
