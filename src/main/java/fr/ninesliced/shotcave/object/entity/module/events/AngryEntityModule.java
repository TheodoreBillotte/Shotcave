package fr.ninesliced.shotcave.object.entity.module.events;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class AngryEntityModule extends GameEntityUpdateModule {

    public static final String ANGRY_PROPERTY = "angry";
    public ConfigModuleContainer moduleContainer = new ConfigModuleContainer();

    public AngryEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        moduleContainer = new ConfigModuleContainer(section);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        setAngry(data, false);
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data)) {
            event.setCancelled(true);
            return;
        }

        moduleContainer.getModules(GameEntityModule.class)
                .forEach(m -> m.onTargetChanged(event, variablesPackage));
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data) && event.getDamage() > 0) {
            setAngry(data, true);
            event.getGameLivingEntity().setShowHealth(true);
            moduleContainer.action(event, variablesPackage);
        }

        if (!isAngry(data))
            return;

        moduleContainer.getModules(GameEntityModule.class)
                .forEach(m -> m.onDamaged(event, variablesPackage));
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.getUpdateModules(GameEntityUpdateModule.class)
                .forEach(m -> m.onUpdate(event, variablesPackage));
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.getModules(GameEntityModule.class)
                .forEach(m -> m.onDamagingGameLivingEntity(event, variablesPackage));
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.getModules(GameEntityModule.class)
                .forEach(m -> m.onDamagingGamePlayer(event, variablesPackage));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.getModules(GameEntityModule.class)
                .forEach(m -> m.onDeath(event, variablesPackage));
    }

    private void setAngry(IDataContainer data, boolean isAngry) {
        data.setBoolean(ANGRY_PROPERTY, isAngry);
    }

    public boolean isAngry(IDataContainer data) {
        if (!data.containsBoolean(ANGRY_PROPERTY))
            return false;
        return data.getBoolean(ANGRY_PROPERTY);
    }
}
