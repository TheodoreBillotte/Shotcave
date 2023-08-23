package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.enemies.TNTZombie;
import fr.theobosse.roguelike.tools.GameMath;
import java.util.function.Predicate;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Explosion {
  public static void spawn(Entity sourceEntity, double range, double damage,
                           Predicate<Entity> filter) {
    spawnGeneric(sourceEntity.getLocation(), sourceEntity, range, damage,
                 filter);
  }

  public static void spawn(Location explosionLoc, double range, double damage,
                           Predicate<Entity> filter) {
    spawnGeneric(explosionLoc, null, range, damage, filter);
  }

  public static void spawn(Entity sourceEntity, double range, double damage,
                           boolean playerFriendly) {
    if (playerFriendly)
      spawnGeneric(sourceEntity.getLocation(), sourceEntity, range, damage,
                   (e) -> (!(e instanceof Player)));
    else
      spawnGeneric(sourceEntity.getLocation(), sourceEntity, range, damage,
                   (e) -> true);
  }

  public static void spawn(Location explosionLoc, double range, double damage,
                           boolean playerFriendly) {
    if (playerFriendly)
      spawnGeneric(explosionLoc, null, range, damage,
                   (e) -> (!(e instanceof Player)));
    else
      spawnGeneric(explosionLoc, null, range, damage, (e) -> true);
  }

  public static void spawnFromEntity(Entity entity, double range, double damage,
                                     boolean playerFriendly) {
    if (playerFriendly)
      spawnGeneric(entity.getLocation(), null, range, damage,
                   (e) -> (!(e instanceof Player || e == entity)));
    else
      spawnGeneric(entity.getLocation(), null, range, damage,
                   (e) -> (!(e == entity)));
  }

  private static void spawnGeneric(@NotNull Location explosionLoc,
                                   @Nullable Entity sourceEntity, double range,
                                   double damage, Predicate<Entity> filter) {
    World world = explosionLoc.getWorld();
    assert world != null;
    world.spawnParticle(Particle.EXPLOSION_HUGE, explosionLoc, 1);
    world.playSound(explosionLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

    for (Entity ent : explosionLoc.getWorld().getNearbyEntities(
             explosionLoc, range, range, range)) {
      if (filter.test(ent) && !GamePlayer.isPlayerGhost(ent)) {
        double dmg =
            getRangeDamage(explosionLoc, ent.getLocation(), range, damage);
        Enemy enemy = Enemy.getEnemy(ent);

        if (enemy != null) {
          enemy.damage(ent, null, dmg, DamageReason.EXPLOSION);
        } else if (ent instanceof Player victim) {
          victim.damage(dmg, sourceEntity);
        }

        if (enemy instanceof TNTZombie) {
          enemy.die(ent);
        }
      }
    }

    int r = (int)Math.round(range);
    for (int ix = -r; ix <= r; ix++) {
      for (int iy = -r; iy <= r; iy++) {
        for (int iz = -r; iz <= r; iz++) {
          if ((ix * ix + iy * iy + iz * iz) <= range * range) {
            Block block = explosionLoc.clone().add(ix, iy, iz).getBlock();
            LootCrate lootCrate = LootCrate.getLootCrate(block);
            if (lootCrate != null)
              lootCrate.open(block);
          }
        }
      }
    }
  }

  /**
   * Returns the damage an entity should take when hit by the explosion. Full
   * damage is applied if victim is within half the range; otherwise it linearly
   * decreases.
   *
   * @param source The explosion source's location
   * @param victim The victim's location
   * @return The damage that should be applied to the victim
   */
  private static double getRangeDamage(Location source, Location victim,
                                       double range, double damage) {
    double distFac = 1 - (source.distance(victim) / range);
    distFac = GameMath.clamp(distFac * 2, 0.0, 1.0);
    return damage * distFac;
  }
}
