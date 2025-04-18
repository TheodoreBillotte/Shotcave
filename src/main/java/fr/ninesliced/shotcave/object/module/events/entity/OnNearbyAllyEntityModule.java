package fr.ninesliced.shotcave.object.module.events.entity;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameAlly;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnNearbyAllyEntityModule extends GameAction implements IUpdateModule {
    private static final String NEARBY_ALLY_ENTITY_TIME = "on-nearby-ally-entity";

    private ConfigModuleContainer moduleContainer;
    private int cooldown;
    private double range;

    public OnNearbyAllyEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        List<String> blacklist = List.of("cooldown", "range");

        this.cooldown = section.getInt("cooldown", 0);
        this.range = section.getDouble("range", 0);
        this.moduleContainer = new ConfigModuleContainer(section, blacklist);
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        Location location;
        if (event instanceof GameEntityEvent entityEvent)
            location = entityEvent.getGameEntity().getEntity().getLocation();
        else if (object instanceof IGameAlly ally)
            location = ally.getEntity().getLocation();
        else
            return;

        setTime(object, getTime(object) + 1);
        if (cooldown > 0 && getTime(object) % cooldown != 0)
            return;

        IGameAlly ally = GameUtil.getNearestAttackableAlly(location, range);
        if (ally == null)
            return;

        ContextVariables contextVariables = new ContextVariables();
        ally.setVariables(contextVariables, "ally");

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();
    }

    private void setTime(IModularObject object, int time) {
        object.getContextVariables().setInt(NEARBY_ALLY_ENTITY_TIME, time);
    }

    private int getTime(IModularObject object) {
        if (!object.getContextVariables().contains(NEARBY_ALLY_ENTITY_TIME)) {
            object.getContextVariables().setInt(NEARBY_ALLY_ENTITY_TIME, 0);
            return 0;
        }
        return object.getContextVariables().getValue(NEARBY_ALLY_ENTITY_TIME).getInt();
    }
}
