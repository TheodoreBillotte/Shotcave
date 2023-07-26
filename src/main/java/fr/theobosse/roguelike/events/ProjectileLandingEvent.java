package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.block.data.type.Snow;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;


public class ProjectileLandingEvent implements Listener {


    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {

        Projectile projectileEntity = event.getEntity();

        DataManager projectileDataManager = new DataManager(projectileEntity);

        if (!projectileDataManager.containsString("summon-mob")) return;

        Enemy mob = Enemy.getEnemy(projectileDataManager.getString("summon-mob"));

        if (mob == null) return;

        mob.spawn(projectileEntity.getLocation());

        projectileEntity.remove();

    }
}
