package fr.ninesliced.shotcave.object.weapon.bullet;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.object.weapon.raycast_gun.RaycastGun;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.function.Predicate;

public class RaycastTravellingBullet extends BukkitRunnable {

    private static final List<TravellingBullet> bullets = new ArrayList<>();

    public RaycastTravellingBullet(Location bulletLoc, Vector bulletDir, double range, RaycastGun weapon, IGameEntity shooter) {
        TravellingBullet bullet = new TravellingBullet(bulletLoc, bulletDir, range, weapon, shooter);
        bullets.add(bullet);

        if (bullets.size() == 1) {
            this.runTaskTimer(Shotcave.instance, 0, 1);
        }
    }
    
    @Override
    public void run() {
        bullets.removeIf(bullet -> !bullet.move());
        if (bullets.isEmpty()) {
            this.cancel();
        }
    }

    public static class TravellingBullet {
        private final World world;
        private final Location bulletLoc;
        private final Vector bulletDir;
        private final double range;
        private final RaycastGun weapon;
        private final IGameEntity shooter;

        private final Set<UUID> entities;
        private double piercing;

        private double distanceTravelled = 0.0;
        private double particleProgress = 0.0;

        public TravellingBullet(Location bulletLoc, Vector bulletDir, double range, RaycastGun weapon, IGameEntity shooter) {
            this.world = bulletLoc.getWorld();
            this.bulletLoc = bulletLoc.clone();
            this.bulletDir = bulletDir.clone();
            this.range = range;
            this.weapon = weapon;
            this.shooter = shooter;

            this.entities = new HashSet<>();
            this.piercing = weapon.getPiercing();
        }

        public boolean move() {
            double tickVelAmount = weapon.getBulletSpeed() / 20; // Amount to travel during this iteration
            Vector tickVelocity = bulletDir.clone().multiply(tickVelAmount); // Amount to travel during this iteration

            Predicate<Entity> hitCondition = weapon.getHitCondition(shooter);
            List<RayTraceResult> entityResults = new ArrayList<>();
            RayTraceResult blockResult = null;

            for (int i = 0; i < this.piercing; i++) {
                RayTraceResult result = world.rayTrace(bulletLoc.clone(), bulletDir.clone(), tickVelAmount,
                        FluidCollisionMode.NEVER, true, weapon.getSize(), (target) -> {
                            if (!hitCondition.test(target) || entities.contains(target.getUniqueId()))
                                return false;
                            entities.add(target.getUniqueId());
                            return true;
                        }
                );

                if (result == null)
                    break;

                if (result.getHitEntity() != null) {
                    entityResults.add(result);
                    this.piercing--;
                } else {
                    blockResult = result;
                    break;
                }
            }

            weapon.onRaytraceHit(blockResult, bulletLoc, shooter, entityResults);

            // Disable particles if they're too close to the eyes
            if (bulletLoc.distanceSquared(shooter.getEntity().getLocation()) >= 0.25 * 0.25)
                weapon.spawnParticlesLine(bulletLoc, bulletDir.clone(), tickVelAmount, particleProgress);

            bulletLoc.add(tickVelocity);
            particleProgress = (particleProgress + tickVelAmount) % weapon.getParticleSpacing();
            distanceTravelled += tickVelAmount;
            return !(distanceTravelled > range) && piercing > 0 && blockResult == null;
        }

        public World getWorld() {
            return world;
        }

        public double getRange() {
            return range;
        }

        public RaycastGun getWeapon() {
            return weapon;
        }

        public IGameEntity getShooter() {
            return shooter;
        }
    }
}