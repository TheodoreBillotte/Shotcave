package fr.bytebroth.shotcave.object.entity.module.events;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.IGameAlly;
import fr.bytebroth.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.bytebroth.shotcave.object.entity.module.tools.ModuleContainer;
import fr.bytebroth.shotcave.tool.GameUtil;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.ContextVariables;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnNearbyAllyEntityModule extends GameEntityUpdateModule {
    private ModuleContainer moduleContainer;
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
        this.moduleContainer = new ModuleContainer(section, blacklist);
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        if (cooldown > 0 && gameEntity.getEntity().getTicksLived() % cooldown != 0)
            return;
        IGameAlly ally = GameUtil.getNearestAttackableAlly(gameEntity.getEntity(), range);
        if (ally == null)
            return;

        ContextVariables contextVariables = new ContextVariables();
        ally.setEntityVariables(contextVariables, "ally");

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage);
        variablesPackage.popLocalVariable();
    }
}
