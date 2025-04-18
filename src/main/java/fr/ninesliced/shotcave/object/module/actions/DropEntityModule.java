package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.LootTableContainerResult;
import org.bukkit.Location;

public class DropEntityModule extends GameAction {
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
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        Location location;
        if (event instanceof GameEntityEvent entityEvent)
            location = entityEvent.getGameEntity().getEntity().getLocation();
        else if (event instanceof GameBulletEvent bulletEvent)
            location = bulletEvent.getBullet().getLocation();
        else
            return;

        ILootTableContainer lootEntry = lootID.get(variablesPackage);
        if (lootEntry == null)
            return;
        lootEntry.dropRandomItems(event.getGame(), location);
    }
}
