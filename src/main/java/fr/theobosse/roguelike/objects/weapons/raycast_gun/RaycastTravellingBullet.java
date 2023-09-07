package fr.theobosse.roguelike.objects.weapons.raycast_gun;

import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Debug;

import java.util.UUID;

public class RaycastTravellingBullet extends BukkitRunnable {
    double distanceTravelled;
    double particleProgress = 0.0;

    World world;
    Location bulletLoc;
    Vector bulletDir;
    double range;
    RaycastGun weapon;
    LivingEntity shooter;
    UUID uuid;

    public RaycastTravellingBullet(Location bulletLoc, Vector bulletDir, double range, RaycastGun weapon, LivingEntity shooter) {
        this.distanceTravelled = 0.0;

        this.weapon = weapon;
        this.world = bulletLoc.getWorld();
        this.shooter = shooter;

        this.bulletLoc = bulletLoc.clone();
        this.bulletDir = bulletDir.clone();
        this.range = range;

        this.uuid = UUID.randomUUID();
    }
    
    @Override
    public void run() {
        DebugUtil.broadcast("bul run " + this.uuid + " | " + distanceTravelled);

        double tickVelAmount = weapon.getBulletSpeed() / 20; // Amount to travel during this iteration
        Vector tickVelocity = bulletDir.clone().multiply(tickVelAmount); // Amount to travel during this iteration

        RayTraceResult rayTraceResult = this.world.rayTrace(bulletLoc.clone(), bulletDir.clone(), tickVelAmount,
            FluidCollisionMode.NEVER, true, 0.2, weapon.getHitCondition(this.shooter)
        );
    
        if (rayTraceResult != null) {
            weapon.onRaytraceHit(rayTraceResult, bulletLoc, shooter);
            this.cancel();
        }
        // Disable particles if they're too close to the eyes
        if (bulletLoc.distanceSquared(shooter.getEyeLocation()) >= 0.25 * 0.25)
            weapon.spawnParticlesLine(bulletLoc, bulletDir.clone(), tickVelAmount, particleProgress);

        bulletLoc.add(tickVelocity);
        particleProgress = (particleProgress + tickVelAmount) % weapon.getParticleSpacing();
        distanceTravelled += tickVelAmount;
        if (distanceTravelled > range) {
            this.cancel();
        }
    }
}