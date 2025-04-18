package fr.ninesliced.shotcave.object.module.branches;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.object.module.tools.CooldownTask;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;

public class DelayEntityModule extends GameAction {
    private IntResult duration;
    private ConfigModuleContainer moduleContainer;

    public DelayEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.duration = section.getInt("cooldown");
        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection(), "cooldown");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        VariablesPackage newVariablesPackage = new VariablesPackage(variablesPackage);
        new CooldownTask(() -> moduleContainer.action(event, newVariablesPackage, object), duration.get(variablesPackage));
    }
}
