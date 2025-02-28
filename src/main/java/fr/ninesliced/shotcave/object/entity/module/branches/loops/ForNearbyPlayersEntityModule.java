package fr.ninesliced.shotcave.object.entity.module.branches.loops;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ModuleContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class ForNearbyPlayersEntityModule extends GameEntityModule {
    private ModuleContainer container;
    private DoubleResult range;

    public ForNearbyPlayersEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.range = getSection().getDouble("range", 0);
        this.container = new ModuleContainer(getSection(), "range");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        double range = this.range.get(variablesPackage);
        GameUtil.getNearbyGamePlayers(event.getGameEntity().getEntity(), range).forEach(player -> {
            ContextVariables playerVariables = new ContextVariables();
            player.setEntityVariables(playerVariables, "target");

            variablesPackage.pushLocalVariable(playerVariables);
            container.action(event, variablesPackage);
            variablesPackage.popLocalVariable();
        });
    }
}
