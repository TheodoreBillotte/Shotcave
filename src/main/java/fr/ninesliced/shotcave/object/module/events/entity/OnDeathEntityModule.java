package fr.ninesliced.shotcave.object.module.events.entity;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerDeathEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class OnDeathEntityModule extends GameAction {
    private ConfigModuleContainer moduleContainer;

    public OnDeathEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-death") ? "" : "on-death";
        moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GamePlayerDeathEvent || event instanceof GameLivingEntityDeathEvent))
            return;

        ContextVariables contextVariables = new ContextVariables();
        if (event instanceof GamePlayerDeathEvent deathEvent && deathEvent.getKiller() != null) {
            deathEvent.getKiller().setVariables(contextVariables, "killer");
        } else if (event instanceof GameLivingEntityDeathEvent deathEvent && deathEvent.getKiller() != null) {
            deathEvent.getKiller().setVariables(contextVariables, "killer");
        }
        moduleContainer.action(event, variablesPackage, object);
    }
}
