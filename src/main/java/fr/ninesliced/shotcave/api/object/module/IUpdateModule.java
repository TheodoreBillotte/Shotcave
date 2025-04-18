package fr.ninesliced.shotcave.api.object.module;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public interface IUpdateModule {
    void onUpdate(GameEvent event, VariablesPackage variables, IModularObject object);
}
