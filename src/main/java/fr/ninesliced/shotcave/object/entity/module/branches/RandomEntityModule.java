package fr.ninesliced.shotcave.object.entity.module.branches;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;

public class RandomEntityModule extends GameEntityModule {
    private ConfigModuleContainer moduleContainer;
    private IntResult probability;

    public RandomEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.probability = section.getInt("probability", 0);
        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection(), "probability");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        GameMath gameMath = new GameMath(event.getGame());
        if (gameMath.randInt(0, 100) > probability.get(variablesPackage))
            return;

        moduleContainer.action(event, variablesPackage);
    }
}
