package fr.theobosse.shotcave.object.entity.module.meta;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.event.EntityEvent;
import fr.theobosse.shotcave.object.entity.module.tools.ModuleContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.StringResult;

import java.util.UUID;

public class ExternalCallEntityModule extends GameEntityModule {
    private StringResult entityId;
    private ModuleContainer container;

    public ExternalCallEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.entityId = section.getString("id", null);
        this.container = new ModuleContainer(section.getConfigurationSection());
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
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
        container.action(new GameEntityEvent(configurableEntity), variablesPackage);
    }
}
