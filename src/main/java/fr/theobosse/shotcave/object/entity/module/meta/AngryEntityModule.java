package fr.theobosse.shotcave.object.entity.module.meta;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.tools.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class AngryEntityModule extends GameEntityUpdateModule {

    public static final String ANGRY_PROPERTY = "angry";
    public ModuleContainer moduleContainer = new ModuleContainer();

    public AngryEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        moduleContainer = new ModuleContainer(section);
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

        moduleContainer.getModules().forEach(module -> module.onTargetChanged(event, variablesPackage));
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data) && event.getDamage() > 0) {
            setAngry(data, true);
            event.getGameLivingEntity().setShowHealth(true);
            moduleContainer.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(event.getGameEntity()), variablesPackage));
        }

        if (!isAngry(data))
            return;

        moduleContainer.getModules().forEach(module -> module.onDamaged(event, variablesPackage));
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity, VariablesPackage variablesPackage) {
        IDataContainer data = gameEntity.getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.getUpdateModules().forEach(module -> module.onUpdate(gameEntity, variablesPackage));
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.getModules().forEach(module -> module.onDamagingGameLivingEntity(event, variablesPackage));
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.getModules().forEach(module -> module.onDamagingGamePlayer(event, variablesPackage));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.getModules().forEach(module -> module.onDeath(event, variablesPackage));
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
