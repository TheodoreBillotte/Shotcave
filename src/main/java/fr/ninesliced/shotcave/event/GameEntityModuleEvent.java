package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.api.object.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.api.object.module.entity.IGameEntityModule;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameEntityModuleEvent implements Listener {

    @EventHandler
    public void onGameEntitySpawn(GameEntitySpawnEvent event) {
        ModuleUtil.callModuleEvent(event, IGameEntityModule.class, IGameEntityModule::onSpawn);
    }

    @EventHandler
    public void onGameEntityDeath(GameLivingEntityDeathEvent event) {
        ModuleUtil.callModuleEvent(event, IGameEntityModule.class, IGameEntityModule::onDeath);
    }

    @EventHandler
    public void onGameEntityChangeTarget(GameLivingEntityChangeTargetEvent event) {
        ModuleUtil.callModuleEvent(event, IGameEntityModule.class, IGameEntityModule::onTargetChanged);
    }

    @EventHandler
    public void onGameEntityDamaged(GameLivingEntityDamagedEvent event) {
        ModuleUtil.callModuleEvent(event, IGameEntityModule.class, IGameEntityModule::onDamaged);
    }

    @EventHandler
    public void onGameEntityDamageGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        ModuleUtil.callModuleEvent(event, IGameEntityModule.class, IGameEntityModule::onDamagingGameLivingEntity);
    }

    @EventHandler
    public void onGameEntityDamageGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        ModuleUtil.callModuleEvent(event, IGameEntityModule.class, IGameEntityModule::onDamagingGamePlayer);
    }

}
