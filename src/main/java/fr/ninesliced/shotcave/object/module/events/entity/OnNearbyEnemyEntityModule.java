package fr.ninesliced.shotcave.object.module.events.entity;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEnemy;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnNearbyEnemyEntityModule extends GameAction implements IUpdateModule {
    private static final String TIME_PROPERTY = "living-time-enemy";

    private ConfigModuleContainer moduleContainer;
    private int cooldown;
    private double range;

    public OnNearbyEnemyEntityModule(ConfigurationContext section) {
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
        if (cooldown > 0 && getLivingTime(object) != cooldown)
            return;

        setLivingTime(object, 0);
        Location location;
        if (object instanceof IGameEnemy enemy)
            location = enemy.getLivingEntity().getLocation();
        else if (object instanceof IBullet bullet)
            location = bullet.getLocation();
        else
            return;

        IGameEnemy ally = GameUtil.getNearestAttackableEnemy(location, range);
        if (ally == null)
            return;

        ContextVariables contextVariables = new ContextVariables();
        ally.setVariables(contextVariables, "enemy");

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();
    }

    public int getLivingTime(IModularObject object) {
        if (!object.getContextVariables().contains(TIME_PROPERTY)) {
            object.getContextVariables().setString(TIME_PROPERTY, "0");
            return 0;
        }

        return Integer.parseInt(object.getContextVariables().getValue(TIME_PROPERTY).getString());
    }

    public void setLivingTime(IModularObject object, int time) {
        object.getContextVariables().setString(TIME_PROPERTY, String.valueOf(time));
    }
}
