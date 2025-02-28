package fr.ninesliced.shotcave.object.entity.module.branches;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.tools.CooldownTask;
import fr.ninesliced.shotcave.object.entity.module.tools.ModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;

public class DelayEntityModule extends GameEntityModule {
    private IntResult duration;
    private ModuleContainer moduleContainer;

    public DelayEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.duration = section.getInt("cooldown");
        this.moduleContainer = new ModuleContainer(section.getConfigurationSection(), "cooldown");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        VariablesPackage newVariablesPackage = new VariablesPackage(variablesPackage);
        new CooldownTask(() -> moduleContainer.action(event, newVariablesPackage), duration.get(variablesPackage));
    }
}
