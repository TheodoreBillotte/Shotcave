package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.StringResult;

public class BroadcastEntityModule extends GameEntityUpdateModule {
    private StringResult message;

    public BroadcastEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.message = getSection().getString("broadcast", "Hello world!");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        String message = this.message.get(variablesPackage);
        event.getGame().broadcast(message);
    }
}
