package fr.ninesliced.shotcave.object.module.branches.loops;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;
import org.bukkit.Location;

public class ForNearbyEntitiesModule extends GameAction {
    private DoubleResult range;
    private ConfigModuleContainer container;

    public ForNearbyEntitiesModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.range = getSection().getDouble("range", 0);
        this.container = new ConfigModuleContainer(getSection().getConfigurationSection(), "modules");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        Location location;
        if (event instanceof GameEntityEvent entityEvent)
            location = entityEvent.getGameEntity().getEntity().getLocation();
        else if (event instanceof GameBulletEvent bulletEvent)
            location = bulletEvent.getBullet().getLocation();
        else return;

        double range = this.range.get(variablesPackage);
        GameUtil.getNearbyEntities(location, range).forEach(entity -> {
            ContextVariables entityVariables = new ContextVariables();
            entity.setVariables(entityVariables, "target");

            variablesPackage.pushLocalVariable(entityVariables);
            container.action(event, variablesPackage, object);
            variablesPackage.popLocalVariable();
        });
    }
}
