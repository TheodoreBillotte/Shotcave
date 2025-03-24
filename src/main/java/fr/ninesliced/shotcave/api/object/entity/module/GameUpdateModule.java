package fr.ninesliced.shotcave.api.object.entity.module;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public abstract class GameUpdateModule extends GameModule implements UpdateModuleEvent<GameEvent> {
    public GameUpdateModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onUpdate(VariablesPackage variables) {
    }
}
