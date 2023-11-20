package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.theobosse.shotcave.manager.EntityManager;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;

public class RetargetEvent implements Listener {

    @EventHandler
    public void onRetarget(EntityTargetLivingEntityEvent event) {
        Entity entity = event.getEntity();
        Entity target = event.getTarget();
        IGameLivingEntity gameEntity = EntityManager.getGameLivingEntityStatic(entity);

        if (target == null || gameEntity == null || !gameEntity.isEnemy())
            return;

        if (!gameEntity.isDamageInteractionLegal(target)) {
            event.setCancelled(true);
            return;
        }

        // Call the retarget event
        GameLivingEntityChangeTargetEvent retargetEvent = new GameLivingEntityChangeTargetEvent(gameEntity, target);
        Bukkit.getPluginManager().callEvent(retargetEvent);
        if (retargetEvent.isCancelled())
            event.setCancelled(true);
    }

    @EventHandler
    public void onAllyRetarget(GameLivingEntityChangeTargetEvent event) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        if (gameEntity == null || !gameEntity.isAlly())
            return;

        Entity target = event.getTarget();
        IGameEntity gameEntityTarget = EntityManager.getGameEntityStatic(target);
        if (gameEntityTarget != null && gameEntityTarget.isAlly() && gameEntity.getLivingEntity() instanceof Mob mob)
            mob.setTarget(GameUtil.getNearestAttackableEnemy(mob, gameEntity.getMobConfig().getRange()).getLivingEntity());
    }
}
