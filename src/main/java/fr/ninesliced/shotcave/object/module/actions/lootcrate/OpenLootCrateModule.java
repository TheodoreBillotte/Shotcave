package fr.ninesliced.shotcave.object.module.actions.lootcrate;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateDamagedEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.GameEntityResult;

public class OpenLootCrateModule extends GameAction {
    private GameEntityResult opener;

    public OpenLootCrateModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.opener = section.getGameEntity("open", null);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity openerEntity = opener.get(event.getGame(), variablesPackage);
        if (object instanceof ILootCrate lootCrate) {
            lootCrate.open(openerEntity, 0, GameLootCrateDamagedEvent.Cause.OPEN, null);
        }
    }
}
