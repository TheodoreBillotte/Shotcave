package fr.ninesliced.shotcave.object.entity.module.events;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnNearbyPlayerEntityModule extends GameEntityUpdateModule {
    private ConfigModuleContainer moduleContainer;
    private int cooldown;
    private double range;

    public OnNearbyPlayerEntityModule(ConfigurationContext section) {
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
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        if (cooldown > 0 && gameEntity.getEntity().getTicksLived() % cooldown != 0)
            return;
        IGamePlayer ally = GameUtil.getNearestGamePlayer(gameEntity.getEntity(), range);
        if (ally == null)
            return;

        ContextVariables contextVariables = new ContextVariables();
        ally.setEntityVariables(contextVariables, "player");

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage);
        variablesPackage.popLocalVariable();
    }
}
