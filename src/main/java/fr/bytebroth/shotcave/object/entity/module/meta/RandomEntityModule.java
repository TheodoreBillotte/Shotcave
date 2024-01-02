package fr.bytebroth.shotcave.object.entity.module.meta;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.object.entity.module.tools.ModuleContainer;
import fr.bytebroth.shotcave.tool.GameMath;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.IntResult;

import java.util.List;

public class RandomEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;
    private IntResult probability;

    public RandomEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        List<String> blacklist = List.of("probability");

        this.probability = section.getInt("probability", 0);
        this.moduleContainer = new ModuleContainer(section.getConfigurationSection(), blacklist);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        GameMath gameMath = new GameMath(event.getGame());
        if (gameMath.randInt(0, 100) > probability.get(variablesPackage))
            return;

        moduleContainer.action(event, variablesPackage);
    }
}
