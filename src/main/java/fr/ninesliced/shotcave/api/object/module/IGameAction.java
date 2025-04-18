package fr.ninesliced.shotcave.api.object.module;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public interface IGameAction {
    //////////////////////////////
    //     ABSTRACT METHODS     //
    /////////////////////////////

    void onLoad();
    void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object);

    ///////////////////////////
    //     GETTER/SETTER     //
    ///////////////////////////

    ConfigurationContext getSection();
}
