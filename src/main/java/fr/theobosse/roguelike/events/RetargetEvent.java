package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.enemies.ShopKeeper;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;

public class RetargetEvent implements Listener {
    @EventHandler
    public void onRetarget(EntityTargetLivingEntityEvent event) {

        Entity entity = event.getEntity();
        Entity target = event.getTarget();

        if (target == null)
            return;
        if (!Enemy.isEnemyTypeClassToPleaseGaspard(entity))
            return;
        if (!Enemy.isDamageInteractionLegal(entity, target)) {
            event.setCancelled(true);
        }

        Enemy attackerEnemy = Enemy.getEnemy(entity);
        if (attackerEnemy instanceof ShopKeeper) {
            DataManager data = new DataManager(entity);
            if (!data.getBoolean("is-mad"))
                event.setCancelled(true);
        }
    }
}
