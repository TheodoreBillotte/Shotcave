package fr.bytebroth.shotcave.object.weapon.bullet;

import fr.bytebroth.shotcave.Shotcave;
import fr.bytebroth.shotcave.api.object.entity.IGameEntity;
import fr.bytebroth.shotcave.object.weapon.raycast_gun.RaycastGun;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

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
        private double distanceTravelled = 0.0;
        private double particleProgress = 0.0;

        public TravellingBullet(Location bulletLoc, Vector bulletDir, double range, RaycastGun weapon, IGameEntity shooter) {
            this.world = bulletLoc.getWorld();
            this.bulletLoc = bulletLoc.clone();
            this.bulletDir = bulletDir.clone();
            this.range = range;
            this.weapon = weapon;
            this.shooter = shooter;
        }

        public boolean move() {
            double tickVelAmount = weapon.getBulletSpeed() / 20; // Amount to travel during this iteration
            Vector tickVelocity = bulletDir.clone().multiply(tickVelAmount); // Amount to travel during this iteration

            RayTraceResult rayTraceResult = this.world.rayTrace(bulletLoc.clone(), bulletDir.clone(), tickVelAmount,
                    FluidCollisionMode.NEVER, true, 0.2, weapon.getHitCondition(shooter));

            if (rayTraceResult != null) {
                weapon.onRaytraceHit(rayTraceResult, bulletLoc, shooter);
                return false;
            }
            // Disable particles if they're too close to the eyes
            if (bulletLoc.distanceSquared(shooter.getEntity().getLocation()) >= 0.25 * 0.25)
                weapon.spawnParticlesLine(bulletLoc, bulletDir.clone(), tickVelAmount, particleProgress);

            bulletLoc.add(tickVelocity);
            particleProgress = (particleProgress + tickVelAmount) % weapon.getParticleSpacing();
            distanceTravelled += tickVelAmount;
            return !(distanceTravelled > range);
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