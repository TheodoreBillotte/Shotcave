package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameEntityModuleEvents implements Listener {

    @EventHandler
    public void onGameEntitySpawn(GameEntitySpawnEvent event) {
        IGameEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onSpawn(event));
    }

    @EventHandler
    public void onGameEntityDeath(GameLivingEntityDeathEvent event) {
        IGameEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onDeath(event));
    }

    @EventHandler
    public void onGameEntityChangeTarget(GameLivingEntityChangeTargetEvent event) {
        IGameEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onTargetChanged(event));
    }

    @EventHandler
    public void onGameEntityDamaged(GameLivingEntityDamagedEvent event) {
        IGameEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onDamaged(event));
    }

    @EventHandler
    public void onGameEntityDamageGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        IGameEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onDamagingGameLivingEntity(event));
    }

    @EventHandler
    public void onGameEntityDamageGameGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        IGameEntity gameEntity = event.getGameEntity();
        gameEntity.getMobConfig().getModules().forEach(module -> module.onDamagingGamePlayer(event));
    }

}
