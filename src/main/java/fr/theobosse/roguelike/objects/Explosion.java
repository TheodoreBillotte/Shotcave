package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.GameMath;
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
    public static void spawn(Entity sourceEntity, double range, double damage, boolean playerFriendly) {
        spawnGeneric(sourceEntity.getLocation(), sourceEntity, range, damage, playerFriendly);
    }

    public static void spawn(Location explosionLoc, double range, double damage, boolean playerFriendly) {
        spawnGeneric(explosionLoc, null, range, damage, playerFriendly);
    }

    private static void spawnGeneric(@NotNull Location explosionLoc, @Nullable Entity sourceEntity, double range, double damage, boolean playerFriendly) {
        World world = explosionLoc.getWorld();
        assert world != null;
        world.spawnParticle(Particle.EXPLOSION_HUGE, explosionLoc, 1);
        world.playSound(explosionLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

        for (Entity ent: explosionLoc.getWorld().getNearbyEntities(explosionLoc, range, range, range)) {
            double dmg = getRangeDamage(explosionLoc, ent.getLocation(), range, damage);
            Enemy enemy = Enemy.getEnemy(ent);
            if (enemy != null) {
                enemy.damage((Damageable) ent, sourceEntity, dmg, DamageReason.EXPLOSION);
            }
            else if (ent instanceof Player victim && !playerFriendly) {
                victim.damage(dmg, sourceEntity);
            }
        }

        int r = (int) Math.round(range);
        for (int ix = -r; ix <= r; ix++) {
            for (int iy = -r; iy <= r; iy++) {
                for (int iz = -r; iz <= r; iz++) {
                    if ((ix*ix + iy*iy + iz*iz) <= range * range) {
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
     * Returns the damage an entity should take when hit by the explosion. Full damage is applied if victim is within
     * half the range; otherwise it linearly decreases.
     * @param source The explosion source's location
     * @param victim The victim's location
     * @return The damage that should be applied to the victim
     */
    private static double getRangeDamage(Location source, Location victim, double range, double damage) {
        double distFac = 1 - (source.distance(victim) / range);
        distFac = GameMath.clamp(distFac * 2, 0.0, 1.0);
        return damage * distFac;
    }
}
