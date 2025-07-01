package fr.ninesliced.shotcave.object.module.events.effect;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectUpdateEvent;
import fr.ninesliced.shotcave.api.event.chemistry.GameReactionTriggerEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class OnReactionTriggerModule extends GameAction {

    private ConfigModuleContainer moduleContainer;

    public OnReactionTriggerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-trigger") ? "" : "on-trigger";
        this.moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameReactionTriggerEvent))
            return;

        this.moduleContainer.action(event, variablesPackage, object);
    }
}
