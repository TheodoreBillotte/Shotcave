package fr.ninesliced.shotcave.object.weapon.bullet;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletExpireEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletHitEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletTravelEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.object.weapon.object.LaserGunObject;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

public class LaserBullet extends Bullet {
    private final int range;
    private final Set<UUID> entities;
    private double piercing;

    private Color particleColor;
    private float particleSize;
    private double particleSpacing;
    private Particle rayParticle;

    public LaserBullet(IGame game, Location bulletLoc, Vector bulletDir, IGunObject weapon, IGameEntity shooter, int range) {
        super(game, bulletLoc, bulletDir, weapon, shooter);

        LaserGunObject gun = (LaserGunObject) this.weapon;

        this.range = range;
        this.piercing = gun.getPiercing();
        this.entities = new HashSet<>();
        this.rayParticle = gun.getRayParticle();
        this.particleColor = gun.getParticleColor();
        this.particleSize = (float) gun.getParticleSize();
        this.particleSpacing = gun.getParticleSpacing();

        BulletManager.getInstance().registerBullet(this);
    }

    @Override
    public Vector getDirection() {
        return bulletDir.clone();
    }

    @Override
    public boolean move() {
        LaserGunObject gun = (LaserGunObject) this.weapon;
        double bulletSpeed = gun.getBulletSpeed();
        if (bulletSpeed <= 0)
            bulletSpeed = Double.MAX_VALUE; // Default speed if not set


        double tickVelAmount = bulletSpeed / 20; // Amount to travel during this iteration
        double remainingRange = range - distanceTravelled;
        tickVelAmount = Math.min(tickVelAmount, remainingRange);
        Vector tickVelocity = bulletDir.clone().multiply(tickVelAmount); // Amount to travel during this iteration

        Predicate<Entity> hitCondition = gun.getHitCondition(shooter);
        List<RayTraceResult> entityResults = new ArrayList<>();

        RayTraceResult blockResult = null;
        RayTraceResult lastResult = null;

        for (int i = 0; i < this.piercing; i++) {
            RayTraceResult result = world.rayTrace(bulletLoc.clone(), bulletDir.clone(), tickVelAmount,
                    FluidCollisionMode.NEVER, true, gun.getSize(), (target) -> {
                        if (!hitCondition.test(target) || entities.contains(target.getUniqueId()))
                            return false;
                        entities.add(target.getUniqueId());
                        return true;
                    }
            );

            if (result == null)
                break;

            lastResult = result;
            if (result.getHitEntity() != null) {
                entityResults.add(result);
                this.piercing--;
            } else {
                blockResult = result;
                break;
            }
        }

        onRaytraceHit(blockResult, bulletLoc, shooter, entityResults, this);

        Location endLocation = getBulletEndLocation(lastResult, bulletLoc, bulletDir, tickVelAmount);
        tickVelAmount = bulletLoc.distance(endLocation);

        spawnParticlesLine(bulletLoc, bulletDir.clone(), tickVelAmount, particleProgress, this);

        bulletLoc.add(tickVelocity);
        particleProgress = (particleProgress + tickVelAmount) % gun.getParticleSpacing();
        distanceTravelled += Math.max(0, tickVelAmount - particleProgress);

        if (distanceTravelled >= range && piercing > 0 && blockResult == null) {
            GameBulletExpireEvent expireEvent = new GameBulletExpireEvent(this);
            Bukkit.getPluginManager().callEvent(expireEvent);
        }

        return !(distanceTravelled >= range) && piercing > 0 && blockResult == null;
    }

    public Location getBulletEndLocation(RayTraceResult rayTraceResult, Location eyeLocation, Vector shootDirection, double localRange) {
        return (rayTraceResult == null || eyeLocation.getWorld() == null) ?
                eyeLocation.clone().add(shootDirection.clone().multiply(localRange)) :
                rayTraceResult.getHitPosition().toLocation(eyeLocation.getWorld());
    }

    public void spawnParticlesLine(Location startLoc, Vector direction, double maxDist, Bullet bullet) {
        spawnParticlesLine(startLoc, direction, maxDist, 0.0, bullet);
    }

    public void spawnParticlesLine(Location startLoc, Vector direction, double maxDist, double startDist, Bullet bullet) {
        Location loc = startLoc.clone();
        Vector directionToAdd = direction.clone().multiply(this.particleSpacing);
        for (double m = startDist; m <= maxDist; m += this.particleSpacing) {
            distanceTravelled += this.particleSpacing;
            GameBulletTravelEvent event = new GameBulletTravelEvent(bullet);
            Bukkit.getPluginManager().callEvent(event);

            loc.add(directionToAdd);
            spawnParticle(loc);
        }
    }

    public void spawnParticle(Location loc) {
        World world = loc.getWorld();
        assert world != null;
        if (this.rayParticle.equals(Particle.DUST)) {
            world.spawnParticle(this.rayParticle, loc, 1, 0, 0, 0, 0.1, getParticleDustOptions());
        } else if (this.rayParticle.equals(Particle.NOTE)) {
            world.spawnParticle(this.rayParticle, loc, 1, 0, 0, 0, 0.1);
        } else {
            world.spawnParticle(this.rayParticle, loc, 1, 0, 0, 0, .01);
        }
    }

    @NotNull
    protected Particle.DustOptions getParticleDustOptions() {
        return new Particle.DustOptions(this.particleColor, this.particleSize);
    }

    public void onRaytraceHit(@Nullable RayTraceResult blockResult, Location startLoc, IGameEntity shooter, List<RayTraceResult> entityResults, Bullet bullet) {
        World world = startLoc.getWorld();
        if (world == null)
            return;

        GameBulletHitEvent hitEvent;
        if (blockResult != null) {
            Block hitBlock = blockResult.getHitBlock();
            Location hitLocation = blockResult.getHitPosition().toLocation(world);

            if (hitBlock != null) {
                // Hit block
                ILootCrate lootCrate = shooter.getGame().getLootCrate(hitBlock);
                if (lootCrate != null)
                    lootCrate.open(shooter);

                // Particles & sounds
                world.spawnParticle(Particle.FALLING_DUST, hitLocation, 8, 0, 0, 0,
                        hitBlock.getType().createBlockData());
                Sound hitSound = hitBlock.getBlockData().getSoundGroup().getBreakSound();
                world.playSound(hitLocation, hitSound, 0.8f, 1f);

                hitEvent = new GameBulletHitEvent(bullet, null, hitBlock);
                Bukkit.getPluginManager().callEvent(hitEvent);
            }
        }

        for (RayTraceResult entityResult : entityResults) {
            Entity entity = entityResult.getHitEntity();
            Location hitLocation = entityResult.getHitPosition().toLocation(world);

            if (entity == null)
                continue;

            IGameEntity gameEntity = GameManager.getInstance().getGameEntity(entity);
            hitEvent = new GameBulletHitEvent(bullet, gameEntity, null);
            Bukkit.getPluginManager().callEvent(hitEvent);

            // Hit entity
            if (gameEntity instanceof IGameLivingEntity livingTarget)
                weapon.hit(shooter, livingTarget, hitLocation);
            else
                entity.remove();
        }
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

    public Color getParticleColor() {
        return particleColor;
    }

    public void setParticleColor(Color particleColor) {
        this.particleColor = particleColor;
    }

    public float getParticleSize() {
        return particleSize;
    }

    public void setParticleSize(float particleSize) {
        this.particleSize = particleSize;
    }

    public double getParticleSpacing() {
        return particleSpacing;
    }

    public void setParticleSpacing(double particleSpacing) {
        this.particleSpacing = particleSpacing;
    }

    public Particle getRayParticle() {
        return rayParticle;
    }

    public void setRayParticle(Particle rayParticle) {
        this.rayParticle = rayParticle;
    }
}
