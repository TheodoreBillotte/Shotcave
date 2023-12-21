package fr.theobosse.shotcave.event;

import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.theobosse.shotcave.api.object.entity.IGameAlly;
import fr.theobosse.shotcave.api.object.entity.IGameEnemy;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tool.GameUtil;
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
        IGameLivingEntity gameEntity = ShotcaveGameManager.getGameLivingEntityStatic(entity);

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
        if (!(gameEntity instanceof IGameAlly ally) || !(gameEntity.getLivingEntity() instanceof Mob mob))
            return;

        Entity target = event.getTarget();
        IGameEntity gameEntityTarget = event.getGame().getEntity(target);

        if (!(gameEntityTarget instanceof IGameEnemy)) {
            mob.setTarget(GameUtil.getNearestAttackableEnemy(mob, gameEntity.getMobConfig().getRange()).getLivingEntity());
        }
        if (mob.getTarget() == null && ally.getSummoner() != null) {
            mob.setTarget(ally.getSummoner().getLivingEntity());
        }
    }
}
