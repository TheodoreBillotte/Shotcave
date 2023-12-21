package fr.theobosse.shotcave.event;

import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameEntityModuleEvent implements Listener {

    @EventHandler
    public void onGameEntitySpawn(GameEntitySpawnEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onSpawn(event));
    }

    @EventHandler
    public void onGameEntityDeath(GameLivingEntityDeathEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onDeath(event));
    }

    @EventHandler
    public void onGameEntityChangeTarget(GameLivingEntityChangeTargetEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onTargetChanged(event));
    }

    @EventHandler
    public void onGameEntityDamaged(GameLivingEntityDamagedEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onDamaged(event));
    }

    @EventHandler
    public void onGameEntityDamageGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onDamagingGameLivingEntity(event));
    }

    @EventHandler
    public void onGameEntityDamageGameGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onDamagingGamePlayer(event));
    }

}
