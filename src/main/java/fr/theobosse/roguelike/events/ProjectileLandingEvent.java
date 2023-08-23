package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.DamageReason;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.util.Vector;

public class ProjectileLandingEvent implements Listener {

  @EventHandler
  public void onProjectileHit(ProjectileHitEvent event) {

    Projectile projectileEntity = event.getEntity();

    Location location = projectileEntity.getLocation();

    if (event.getHitBlock() != null) {
      location = event.getHitBlock()
                     .getLocation()
                     .add(event.getHitBlockFace().getDirection())
                     .add(new Vector(.5, 0, .5));
    }

    DataManager projectileDataManager = new DataManager(projectileEntity);

    if (!projectileDataManager.containsString("player-id"))
      return;
    if (projectileDataManager.containsDouble("damage")) {
      double damage = projectileDataManager.getDouble("damage");
      Entity hitEntity = event.getHitEntity();
      if (hitEntity instanceof Damageable damageable) {
        if (Enemy.isEnemy(hitEntity)) {
          Enemy hitEnemy = Enemy.getEnemy(hitEntity);
          Player attacker = Bukkit.getPlayer(
              UUID.fromString(projectileDataManager.getString("player-id")));

          hitEnemy.damage(hitEntity, attacker, damage, DamageReason.PROJECTILE);
        } else {
          damageable.damage(damage);
        }
      }
    }

    if (!projectileDataManager.containsString("summon-mob"))
      return;

    Enemy mob = Enemy.getEnemy(projectileDataManager.getString("summon-mob"));
    Player player = Bukkit.getPlayer(
        UUID.fromString(projectileDataManager.getString("player-id")));

    if (player == null)
      return;
    if (mob == null)
      return;

    Entity ally = mob.spawn(location, player);

    if (ally instanceof Tameable tameable) {
      tameable.setOwner(player);
    }

    projectileEntity.remove();
  }
}
