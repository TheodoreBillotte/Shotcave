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
import fr.ninesliced.shotcave.variables.types.StringResult;
import org.bukkit.configuration.ConfigurationSection;

import java.util.UUID;

public class ExternalCallEntityModule extends GameAction {
    private StringResult entityId;
    private ConfigModuleContainer container;

    public ExternalCallEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.entityId = section.getString("id", null);
        this.container = new ConfigModuleContainer(section.getConfigurationSection(), "modules");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        String entityId = this.entityId.get(variablesPackage);
        if (entityId == null) return;

        UUID uuid;
        try {
            uuid = UUID.fromString(entityId);
        } catch (IllegalArgumentException e) {
            LoggerUtil.warning("Invalid entity id '" + entityId + "' !");
            return;
        }

        IGameEntity entity = event.getGame().getEntity(uuid);
        if (entity == null)
            entity = event.getGame().getGamePlayer(uuid);
        if (!(entity instanceof IGameConfigurableEntity configurableEntity))
            return;

        VariablesPackage newVariablesPackage = new VariablesPackage(entity);
        newVariablesPackage.addLocalVariables(variablesPackage);
        container.action(new GameEntityEvent(configurableEntity), variablesPackage, configurableEntity);
    }
}
