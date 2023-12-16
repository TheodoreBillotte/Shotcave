package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.GameEntityModuleManager;
import fr.theobosse.shotcave.object.entity.module.custom.Phase;
import org.bukkit.configuration.ConfigurationSection;

public class AngryEntityModule extends GameEntityUpdateModule {

    public static final String ANGRY_PROPERTY = "angry";
    public Phase phase = new Phase();

    public AngryEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        for (String moduleKey : section.getKeys(false)) {
            ConfigurationSection moduleSection = section.getConfigurationSection(moduleKey);
            if (moduleSection == null)
                moduleSection = section;

            GameEntityModule module = GameEntityModuleManager.getModuleStatic(moduleKey, moduleSection);
            if (module == null)
                continue;
            phase.addModule(module);
            module.onLoad();
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        setAngry(data, false);
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data)) {
            event.setCancelled(true);
            return;
        }

        phase.getModules().forEach(module -> module.onTargetChanged(event));
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data) && event.getDamage() > 0) {
            setAngry(data, true);
            event.getGameLivingEntity().setShowHP(true);
            phase.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(event.getGameEntity())));
        }

        if (!isAngry(data))
            return;

        phase.getModules().forEach(module -> module.onDamaged(event));
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        IDataContainer data = gameEntity.getDataContainer();
        if (!isAngry(data))
            return;

        phase.getUpdateModules().forEach(module -> module.onUpdate(gameEntity));
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        phase.getModules().forEach(module -> module.onDamagingGameLivingEntity(event));
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        phase.getModules().forEach(module -> module.onDamagingGamePlayer(event));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        if (!isAngry(data))
            return;

        phase.getModules().forEach(module -> module.onDeath(event));
    }

    private void setAngry(IDataContainer data, boolean isAngry) {
        data.setBoolean(ANGRY_PROPERTY, isAngry);
    }

    public boolean isAngry(IDataContainer data) {
        return data.getBoolean(ANGRY_PROPERTY);
    }
}
