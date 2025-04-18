package fr.ninesliced.shotcave.api.object.module;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public abstract class GameAction implements IGameAction {
    private final ConfigurationContext section;

    public GameAction(ConfigurationContext section) {
        this.section = section;
    }

    //////////////////////////////
    //     ABSTRACT METHODS     //
    /////////////////////////////

    abstract public void onLoad();
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {}

    ///////////////////////////
    //     GETTER/SETTER     //
    ///////////////////////////

    public ConfigurationContext getSection() {
        return section;
    }
}
