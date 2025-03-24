package fr.ninesliced.shotcave.api.object.entity.module.entity;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.UpdateModuleEvent;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public abstract class GameEntityUpdateModule extends GameEntityModule implements UpdateModuleEvent<GameEntityEvent> {
    public GameEntityUpdateModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onUpdate(VariablesPackage variables) {
    }
}
