package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.theobosse.shotcave.objects.enemies.Enemy;
import fr.theobosse.shotcave.objects.enemies.ShopKeeper;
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

        if (target == null || !Enemy.isEnemy(entity))
            return;

        if (!Enemy.isDamageInteractionLegal(entity, target)) {
            event.setCancelled(true);
            return;
        }

        Enemy attackerEnemy = Enemy.getEnemy(entity);
        if (attackerEnemy instanceof ShopKeeper) {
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
