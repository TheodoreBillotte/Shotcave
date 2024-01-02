package fr.bytebroth.shotcave.api.object.entity.module;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;

public abstract class GameEntityUpdateModule extends GameEntityModule {
    public GameEntityUpdateModule(ConfigurationContext section) {
        super(section);
    }

    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {}
}
