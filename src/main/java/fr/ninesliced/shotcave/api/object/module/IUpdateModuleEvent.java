package fr.ninesliced.shotcave.api.object.module;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public interface IUpdateModuleEvent<T extends GameEvent> extends IUpdateModule {
    void onUpdate(T event, VariablesPackage variablesPackage);
}
