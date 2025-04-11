package fr.ninesliced.shotcave.object.weapon.bullet;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletExpireEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.object.weapon.raycast_gun.RaycastGun;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.function.Predicate;

public class LaserBullet extends Bullet {
    private final int range;
    private final Set<UUID> entities;
    private double piercing;

    public LaserBullet(IGame game, Location bulletLoc, Vector bulletDir, IGun weapon, IGameEntity shooter, int range) {
        super(game, bulletLoc, bulletDir, weapon, shooter);

        this.range = range;
        this.entities = new HashSet<>();

        move();
        BulletManager.getInstance().registerBullet(this);
    }

    @Override
    public boolean move() {
        double tickVelAmount = ((RaycastGun)this.weapon).getBulletSpeed() / 20; // Amount to travel during this iteration
        Vector tickVelocity = bulletDir.clone().multiply(tickVelAmount); // Amount to travel during this iteration

        Predicate<Entity> hitCondition = weapon.getHitCondition(shooter);
        List<RayTraceResult> entityResults = new ArrayList<>();
        RayTraceResult blockResult = null;

        for (int i = 0; i < this.piercing; i++) {
            RayTraceResult result = world.rayTrace(bulletLoc.clone(), bulletDir.clone(), tickVelAmount,
                    FluidCollisionMode.NEVER, true, ((RaycastGun)this.weapon).getSize(), (target) -> {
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

        ((RaycastGun)this.weapon).onRaytraceHit(blockResult, bulletLoc, shooter, entityResults, this);

        // Disable particles if they're too close to the eyes
        if (bulletLoc.distanceSquared(shooter.getEntity().getLocation()) >= 0.25 * 0.25)
            ((RaycastGun)this.weapon).spawnParticlesLine(bulletLoc, bulletDir.clone(), tickVelAmount, particleProgress, this);

        bulletLoc.add(tickVelocity);
        particleProgress = (particleProgress + tickVelAmount) % ((RaycastGun)this.weapon).getParticleSpacing();
        distanceTravelled += tickVelAmount;

        if (distanceTravelled <= range && piercing > 0 && blockResult == null) {
            GameBulletExpireEvent expireEvent = new GameBulletExpireEvent(this);
            Bukkit.getPluginManager().callEvent(expireEvent);
        }

        return !(distanceTravelled > range) && piercing > 0 && blockResult == null;
    }

    public Set<UUID> getEntities() {
        return entities;
    }

    public int getRange() {
        return range;
    }

    public double getPiercing() {
        return piercing;
    }

    public void setPiercing(double piercing) {
        this.piercing = piercing;
    }
}
