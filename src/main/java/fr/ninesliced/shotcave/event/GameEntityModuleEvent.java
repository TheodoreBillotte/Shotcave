package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameEntityModuleEvent implements Listener {

    @EventHandler
    public void onGameEntitySpawn(GameEntitySpawnEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules(GameEntityModule.class).forEach(module -> module.onSpawn(event, new VariablesPackage(gameEntity)));
        ArmorManager.getFullArmor(gameEntity).forEach(
                m -> m.getModules(GameEntityModule.class).forEach(
                        module -> module.onSpawn(event, new VariablesPackage(gameEntity))
                )
        );
    }

    @EventHandler
    public void onGameEntityDeath(GameLivingEntityDeathEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules(GameEntityModule.class).forEach(module -> module.onDeath(event, new VariablesPackage(gameEntity)));
        ArmorManager.getFullArmor(gameEntity).forEach(
                m -> m.getModules(GameEntityModule.class).forEach(
                        module -> module.onDeath(event, new VariablesPackage(gameEntity))
                )
        );
    }

    @EventHandler
    public void onGameEntityChangeTarget(GameLivingEntityChangeTargetEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules(GameEntityModule.class).forEach(module -> module.onTargetChanged(event, new VariablesPackage(gameEntity)));
        ArmorManager.getFullArmor(gameEntity).forEach(
                m -> m.getModules(GameEntityModule.class).forEach(
                        module -> module.onTargetChanged(event, new VariablesPackage(gameEntity))
                )
        );
    }

    @EventHandler
    public void onGameEntityDamaged(GameLivingEntityDamagedEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules(GameEntityModule.class).forEach(module -> module.onDamaged(event, new VariablesPackage(gameEntity)));
        ArmorManager.getFullArmor(gameEntity).forEach(
                m -> m.getModules(GameEntityModule.class).forEach(
                        module -> module.onDamaged(event, new VariablesPackage(gameEntity))
                )
        );
    }

    @EventHandler
    public void onGameEntityDamageGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules(GameEntityModule.class).forEach(module -> module.onDamagingGameLivingEntity(event, new VariablesPackage(gameEntity)));
        ArmorManager.getFullArmor(gameEntity).forEach(
                m -> m.getModules(GameEntityModule.class).forEach(
                        module -> module.onDamagingGameLivingEntity(event, new VariablesPackage(gameEntity))
                )
        );
    }

    @EventHandler
    public void onGameEntityDamageGameGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules(GameEntityModule.class).forEach(module -> module.onDamagingGamePlayer(event, new VariablesPackage(gameEntity)));
        ArmorManager.getFullArmor(gameEntity).forEach(
                m -> m.getModules(GameEntityModule.class).forEach(
                        module -> module.onDamagingGamePlayer(event, new VariablesPackage(gameEntity))
                )
        );
    }

}
