package fr.ninesliced.shotcave.object.module.branches;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.GameEntityResult;
import fr.ninesliced.shotcave.variables.types.StringResult;
import org.bukkit.configuration.ConfigurationSection;

import java.util.UUID;

public class ExternalCallEntityModule extends GameAction {
    private ConfigModuleContainer container;
    private GameEntityResult entity;

    public ExternalCallEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.entity = section.getGameEntity("id", null);
        this.container = new ConfigModuleContainer(section.getConfigurationSection(), "modules");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity entity = this.entity.get(event.getGame(), variablesPackage);
        if (!(entity instanceof IGameConfigurableEntity configurableEntity))
            return;

        VariablesPackage newVariablesPackage = new VariablesPackage(entity);
        newVariablesPackage.addLocalVariables(variablesPackage);
        container.action(new GameEntityEvent(configurableEntity), variablesPackage, configurableEntity);
    }
}
