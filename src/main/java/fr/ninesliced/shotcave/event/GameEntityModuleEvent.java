package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameEntityModuleEvent implements Listener {

    @EventHandler
    public void onGameEntitySpawn(GameEntitySpawnEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGameEntityDeath(GameLivingEntityDeathEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGameEntityChangeTarget(GameLivingEntityChangeTargetEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGameEntityDamaged(GameLivingEntityDamagedEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGameEntityDamageGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGameEntityDamageGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

}
