package fr.ninesliced.shotcave.object.entity.module.events;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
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

        moduleContainer.onTargetChanged(event, variablesPackage);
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

        moduleContainer.onDamaged(event, variablesPackage);
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.onUpdate(event, variablesPackage);
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.onDamagingGameLivingEntity(event, variablesPackage);
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.onDamagingGamePlayer(event, variablesPackage);
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        moduleContainer.onDeath(event, variablesPackage);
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
