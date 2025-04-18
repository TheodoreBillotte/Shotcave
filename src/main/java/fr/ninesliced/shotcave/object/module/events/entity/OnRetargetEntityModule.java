package fr.ninesliced.shotcave.object.module.events.entity;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.manager.EntityManager;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;

import java.util.List;

public class OnRetargetEntityModule extends GameAction {
    private ConfigModuleContainer moduleContainer;
    private BooleanResult cancel;

    public OnRetargetEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        List<String> blacklist = List.of("cancel");

        this.cancel = section.getBoolean("cancel", false);
        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection(), blacklist);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameLivingEntityChangeTargetEvent targetEvent))
            return;

        targetEvent.setCancelled(cancel.get(variablesPackage));

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setString("event_cancel", () -> String.valueOf(targetEvent.isCancelled()));
        IGameLivingEntity target = EntityManager.getInstance().getGameLivingEntity(targetEvent.getTarget());
        if (target != null)
            target.setVariables(contextVariables, "target");

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();
    }
}
