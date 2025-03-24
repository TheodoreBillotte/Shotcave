package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.StringResult;

public class BroadcastEntityModule extends GameEntityModule {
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
