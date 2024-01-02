package fr.bytebroth.shotcave.object.entity.module.meta;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.object.entity.module.tools.CooldownTask;
import fr.bytebroth.shotcave.object.entity.module.tools.ModuleContainer;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.IntResult;

import java.util.List;

public class DelayEntityModule extends GameEntityModule {
    private IntResult duration;
    private ModuleContainer moduleContainer;

    public DelayEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        List<String> blacklist = List.of("cooldown");

        this.duration = section.getInt("cooldown");
        this.moduleContainer = new ModuleContainer(section.getConfigurationSection(), blacklist);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        VariablesPackage newVariablesPackage = new VariablesPackage(variablesPackage);
        new CooldownTask(() -> moduleContainer.action(event, newVariablesPackage), duration.get(variablesPackage));
    }
}
