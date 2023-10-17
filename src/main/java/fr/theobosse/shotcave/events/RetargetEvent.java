package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.manager.EntityManager;
import fr.theobosse.shotcave.objects.entities.GameLivingEntity;
import fr.theobosse.shotcave.objects.entities.random_enemy_class.ShopKeeper;
import fr.theobosse.shotcave.tools.DataManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;

public class RetargetEvent implements Listener {
    @EventHandler
    public void onRetarget(EntityTargetLivingEntityEvent event) {
        Entity entity = event.getEntity();
        Entity target = event.getTarget();
        IGameLivingEntity gameEntity = EntityManager.getGameLivingEntity(entity);

        if (target == null || gameEntity == null || !gameEntity.isEnemy())
            return;

        if (!gameEntity.isDamageInteractionLegal(target)) {
            event.setCancelled(true);
            return;
        }

        IGameLivingEntity gameTarget = EntityManager.getGameLivingEntity(target);
        if (gameTarget == null)
            return;

        if (gameTarget.getMobConfig() instanceof ShopKeeper) {
            DataManager data = new DataManager(entity);
            if (!data.getBoolean("is-mad")) {
                event.setCancelled(true);
                return;
            }
        }

        // Call the retarget event
        GameLivingEntityChangeTargetEvent retargetEvent = new GameLivingEntityChangeTargetEvent(attackerEnemy, target);
        Bukkit.getPluginManager().callEvent(retargetEvent);
        if (retargetEvent.isCancelled())
            event.setCancelled(true);
    }
}
