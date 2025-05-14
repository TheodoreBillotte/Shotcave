package fr.ninesliced.shotcave.object.module.branches;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;

public class RandomEntityModule extends GameAction {
    private ConfigModuleContainer moduleContainer;
    private IntResult probability;

    public RandomEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.probability = section.getInt("probability", 0);
        this.moduleContainer = new ConfigModuleContainer(section, "modules");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        GameMath gameMath = new GameMath(event.getGame());
        int prob = probability.get(variablesPackage);
        if (prob < 100 && gameMath.randInt(0, 100) >= prob)
            return;

        moduleContainer.action(event, variablesPackage, object);
    }
}
