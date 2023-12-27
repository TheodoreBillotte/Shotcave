package fr.theobosse.shotcave.api.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;

public abstract class GameEntityUpdateModule extends GameEntityModule {
    public GameEntityUpdateModule(ConfigurationContext section) {
        super(section);
    }

    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {}
}
