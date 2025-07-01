package fr.ninesliced.shotcave.object.module.events.effect;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectApplyEvent;
import fr.ninesliced.shotcave.api.event.chemistry.GameEffectRemoveEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class OnEffectRemoveModule extends GameAction {

    private ConfigModuleContainer moduleContainer;

    public OnEffectRemoveModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-remove") ? "" : "on-effect-remove";
        this.moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameEffectRemoveEvent))
            return;

        this.moduleContainer.action(event, variablesPackage, object);
    }
}
