package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectApplyEvent;
import fr.ninesliced.shotcave.api.event.chemistry.GameEffectRemoveEvent;
import fr.ninesliced.shotcave.api.event.chemistry.GameEffectUpdateEvent;
import fr.ninesliced.shotcave.api.event.chemistry.GameReactionTriggerEvent;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameEffectModuleListener implements Listener {

    @EventHandler
    public void onEffectApply(GameEffectApplyEvent event) {
        VariablesPackage variables = new VariablesPackage(event.getEffect().getEntity());

        variables.pushLocalVariable(event.getEffect().getContextVariables());
        event.getEffect().getEffect().getModules()
                .forEach(m -> m.action(event, variables, event.getEffect()));
        variables.popLocalVariable();
    }

    @EventHandler
    public void onEffectUpdate(GameEffectUpdateEvent event) {
        VariablesPackage variables = new VariablesPackage(event.getEffect());

        variables.pushLocalVariable(event.getEffect().getContextVariables());
        event.getEffect().getEffect().getModules()
                .forEach(m -> m.action(event, variables, event.getEffect()));
        variables.popLocalVariable();
    }

    @EventHandler
    public void onEffectRemove(GameEffectRemoveEvent event) {
        VariablesPackage variables = new VariablesPackage(event.getEffect());

        variables.pushLocalVariable(event.getEffect().getContextVariables());
        event.getEffect().getEffect().getModules()
                .forEach(m -> m.action(event, variables, event.getEffect()));
        variables.popLocalVariable();
    }

    @EventHandler
    public void onReactionTrigger(GameReactionTriggerEvent event) {
        VariablesPackage variables = new VariablesPackage(event.getReaction());

        variables.pushLocalVariable(event.getReaction().getContextVariables());
        event.getReaction().getReaction().getModules()
                .forEach(m -> m.action(event, variables, event.getReaction()));
        variables.popLocalVariable();
    }

}
