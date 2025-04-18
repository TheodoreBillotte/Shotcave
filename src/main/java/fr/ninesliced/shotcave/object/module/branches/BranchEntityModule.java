package fr.ninesliced.shotcave.object.module.branches;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class BranchEntityModule extends GameAction implements IUpdateModule {

    List<ConfigModuleContainer> branches = new ArrayList<>();

    public BranchEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        section.getKeys(false).forEach(key -> branches.add(new ConfigModuleContainer(section.getConfigurationSection(key))));
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        branches.forEach(branch ->
                branch.getUpdateModules().forEach(m -> m.onUpdate(event, variablesPackage, object))
        );
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        branches.forEach(branch -> branch.action(event, variablesPackage, object));
    }
}
