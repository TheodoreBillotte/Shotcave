package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

public class RetargetEvent implements Listener {
    @EventHandler
    public void onRetarget(EntityTargetLivingEntityEvent event){
        Entity entity = event.getEntity();
        Entity target = event.getTarget();
        if (!Enemy.isEnemy(entity) && (target instanceof Player || !Enemy.isEnemy(target))){event.setCancelled(true);}
    }
}
