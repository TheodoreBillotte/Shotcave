package fr.ninesliced.shotcave.api.object.entity.module;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public interface UpdateModuleEvent<T extends GameEvent> extends UpdateModule {
    void onUpdate(T event, VariablesPackage variablesPackage);
}
