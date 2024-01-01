package fr.theobosse.shotcave.object.entity.module.branches.loops;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.tools.ModuleContainer;
import fr.theobosse.shotcave.tool.EntityUtil;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.ContextVariables;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.DoubleResult;

import java.util.List;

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

            variablesPackage.addLocalVariable(playerVariables);
            container.action(event, variablesPackage);
            variablesPackage.popLocalVariable();
        });
    }
}
