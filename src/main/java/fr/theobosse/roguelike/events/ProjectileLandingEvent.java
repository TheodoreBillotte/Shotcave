package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.block.data.type.Snow;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;

import java.util.UUID;


public class ProjectileLandingEvent implements Listener {


    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {

        Projectile projectileEntity = event.getEntity();

        DataManager projectileDataManager = new DataManager(projectileEntity);

        if (!projectileDataManager.containsString("summon-mob")) return;
        if (!projectileDataManager.containsString("player-id")) return;

        Enemy mob = Enemy.getEnemy(projectileDataManager.getString("summon-mob"));
        Player player = Bukkit.getPlayer(UUID.fromString(projectileDataManager.getString("player-id")));

        if (player == null) return;
        if (mob == null) return;

        Entity ally = mob.spawn(projectileEntity.getLocation());

        if (ally instanceof Tameable tameable){
            tameable.setOwner(player);
        }

        projectileEntity.remove();

    }
}
