package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameModule;
import fr.ninesliced.shotcave.api.object.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.StringResult;

public class BroadcastEntityModule extends GameModule {
    private StringResult message;

    public BroadcastEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.message = getSection().getString("broadcast", "Hello world!");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage) {
        String message = this.message.get(variablesPackage);
        event.getGame().broadcast(message);
    }
}
