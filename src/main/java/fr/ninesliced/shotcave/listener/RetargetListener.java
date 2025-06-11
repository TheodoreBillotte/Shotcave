package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.ninesliced.shotcave.api.object.entity.*;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.GameUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;

public class RetargetListener implements Listener {

    @EventHandler
    public void onRetarget(EntityTargetLivingEntityEvent event) {
        Entity entity = event.getEntity();
        Entity target = event.getTarget();
        IGameLivingEntity gameEntity = GameManager.getInstance().getGameLivingEntity(entity);

        if (target == null || gameEntity == null || !gameEntity.isEnemy())
            return;
        IGameConfigurableEntity gameEntityTarget = GameManager.getInstance().getGameConfigurableEntity(target);

        if (!gameEntity.isDamageInteractionLegal(gameEntityTarget)) {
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
            IGameEnemy enemy = GameUtil.getNearestAttackableEnemy(mob.getLocation(), gameEntity.getMobConfig().getRange());
            if (enemy != null)
                mob.setTarget(enemy.getLivingEntity());
        }
        if (mob.getTarget() == null && ally.getSummoner() != null) {
            mob.setTarget(ally.getSummoner().getLivingEntity());
        }
    }
}
