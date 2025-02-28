package fr.ninesliced.shotcave.api.object.entity.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public abstract class GameEntityUpdateModule extends GameEntityModule {
    public GameEntityUpdateModule(ConfigurationContext section) {
        super(section);
    }

    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {}
}
