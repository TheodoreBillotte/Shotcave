package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.LootTableContainerResult;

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
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        ILootTableContainer lootEntry = lootID.get(variablesPackage);
        if (lootEntry == null)
            return;
        lootEntry.dropRandomItems(event.getGame(), event.getGameEntity().getEntity().getLocation());
    }
}
