package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.loots.ILootTableContainer;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.LootTableContainerResult;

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
