package fr.theobosse.shotcave.object.weapon.raycast_gun;

import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.object.lootcrate.LootCrate;
import fr.theobosse.shotcave.object.lootcrate.LootCrateManager;
import fr.theobosse.shotcave.object.weapon.Gun;
import fr.theobosse.shotcave.object.weapon.bullet.RaycastTravellingBullet;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.MainHand;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.Random;
import java.util.function.Predicate;

public class RaycastGun extends Gun {
    public final Particle rayParticle;
    private final double range;
    private final double rangeRandomness;
    private final double particleSpacing;

    private final double bulletSpeed; // In meters per second
    private final double particleSize;
    private final Color particleColor;

    public RaycastGun(ConfigurationSection section) {
        super(section);

        this.range = section.getDouble("range");
        this.rangeRandomness = section.getDouble("range-randomness");
        this.bulletSpeed = section.getDouble("bullet-speed", 0f);

        this.rayParticle = Particle.valueOf(section.getString("particle.type", "REDSTONE").toUpperCase());
        this.particleSpacing = section.getDouble("particle.spacing", 0.1f);
        this.particleSize = section.getDouble("particle.size", 0.5f);
        this.particleColor = Color.fromRGB(
                section.getInt("particle.color.r", 50),
                section.getInt("particle.color.g", 50),
                section.getInt("particle.color.b", 50)
        );
    }

    @Override
    public void initLore() {
        super.initLore();
        if (this.rangeRandomness == 0)
            itemLore.add(Text.format("weapon.lore.range-single", this.range), 4);
        else
            itemLore.add(Text.format("weapon.lore.range-double", (this.range - this.rangeRandomness), (this.range + this.rangeRandomness)), 4);

        if (this.bulletSpeed != 0.0)
            itemLore.add(Text.format("weapon.lore.bullet-speed", this.bulletSpeed), 4);
    }

    public void shootBullet(IGameEntity shooter, Location location, Vector shootDirection) {
        if (this.bulletSpeed == 0)
            shootInstantBullet(shooter,  location, shootDirection);
        else
            shootTravellingBullet(shooter, location, shootDirection);
    }

    /**
     * Emulates a bullet that travels gradually through time to its destination.
     *
     * @param shooter         The player that is shooting
     * @param shootDirection The direction to shoot the bullet
     */
    public void shootTravellingBullet(IGameEntity shooter, Location location, Vector shootDirection) {
        new RaycastTravellingBullet(location, shootDirection, getRandomRange(), this, shooter);
    }

    /**
     * Emulates a bullet that travels instantly to its destination.
     *
     * @param shooter         The player that is shooting
     * @param shootDirection The direction to shoot the bullet
     */
    public void shootInstantBullet(IGameEntity shooter, Location location, Vector shootDirection) {
        World world = location.getWorld();
        if (world == null)
            return;
        double localRange = getRandomRange();

        Predicate<Entity> hitCondition = getHitCondition(shooter);
        RayTraceResult rayTraceResult = world.rayTrace(location, shootDirection, localRange,
                FluidCollisionMode.NEVER, true, 0.2, hitCondition
        );

        if (rayTraceResult != null)
            onRaytraceHit(rayTraceResult, location, shooter);

        // Particles
        Location endLocation = getBulletEndLocation(rayTraceResult, location, shootDirection, localRange);
        double maxDist = (rayTraceResult == null) ? localRange : location.distance(endLocation);

        MainHand hand = (shooter instanceof Player player) ? player.getMainHand() : MainHand.RIGHT;
        Location startLocation = getBulletStartLocation(location, shootDirection, hand);
        Vector particleDirection = endLocation.toVector().subtract(startLocation.toVector()).normalize();

        spawnParticlesLine(startLocation, particleDirection, maxDist);
    }

    public Location getBulletStartLocation(Location eyeLocation, Vector shootDirection, MainHand hand) {
        Location upDirection = eyeLocation.clone();
        upDirection.setPitch(eyeLocation.getPitch() - 90);
        // Slightly offset the start position to the right so that it's not in the middle of the view
        Vector rightVector = shootDirection.getCrossProduct(upDirection.getDirection());

        return eyeLocation.clone().add(rightVector.multiply(0.25 * (hand == MainHand.RIGHT ? 1 : -1)));
    }

    public Location getBulletEndLocation(RayTraceResult rayTraceResult, Location eyeLocation, Vector shootDirection, double localRange) {
        return (rayTraceResult == null || eyeLocation.getWorld() == null) ?
                eyeLocation.clone().add(shootDirection.clone().multiply(localRange)) :
                rayTraceResult.getHitPosition().toLocation(eyeLocation.getWorld());
    }

    public void spawnParticlesLine(Location startLoc, Vector direction, double maxDist) {
        spawnParticlesLine(startLoc, direction, maxDist, 0.0);
    }

    public void spawnParticlesLine(Location startLoc, Vector direction, double maxDist, double startDist) {
        Location loc = startLoc.clone();
        Vector directionToAdd = direction.clone().multiply(particleSpacing);
        for (double m = startDist; m <= maxDist; m += particleSpacing) {
            loc.add(directionToAdd);
            spawnParticle(loc);
        }
    }

    public void spawnParticle(Location loc) {
        World world = loc.getWorld();
        assert world != null;
        if (rayParticle.equals(Particle.REDSTONE)) {
            world.spawnParticle(rayParticle, loc, 1, 0, 0, 0, 0.1,
                    getParticleDustOptions());
//        } else if (rayParticle.equals(Particle.NOTE)) {
//            world.spawnParticle(rayParticle, loc, 1, 0, 0, 0, 0.1,
//                    new Particle.);
        } else {
            world.spawnParticle(rayParticle, loc, 1, 0, 0, 0, .01);
        }
    }

    @NotNull
    protected Particle.DustOptions getParticleDustOptions() {
        return new Particle.DustOptions(this.particleColor, (float) this.particleSize);
    }

    public void onRaytraceHit(RayTraceResult rayTraceResult, Location startLoc, IGameEntity shooter) {
        World world = startLoc.getWorld();
        if (world == null)
            return;

        Block hitBlock = rayTraceResult.getHitBlock();
        Entity entity = rayTraceResult.getHitEntity();
        Location hitLocation = rayTraceResult.getHitPosition().toLocation(world);
        if (hitBlock != null) {
            // Hit block
            if (LootCrateManager.isLootCrate(shooter.getGame(), hitBlock))
                LootCrateManager.onShot(hitBlock, shooter);

            // Particles & sounds
            world.spawnParticle(Particle.BLOCK_DUST, hitLocation, 8, 0, 0, 0,
                    hitBlock.getType().createBlockData());
            Sound hitSound = hitBlock.getBlockData().getSoundGroup().getBreakSound();
            world.playSound(hitLocation, hitSound, 0.8f, 1f);
        } else if (entity != null) {
            // Hit entity
            IGameLivingEntity livingTarget = ShotcaveGameManager.getGameLivingEntityStatic(entity);

            if (livingTarget != null)
                this.hit(shooter, livingTarget, hitLocation);
            else
                entity.remove();
        }
    }

    private double getRandomRange() {
        return this.getRange() + (new Random().nextDouble(2) - 1D) * this.getRangeRandomness();
    }

    public double getRange() {
        return range;
    }

    public double getRangeRandomness() {
        return rangeRandomness;
    }

    public double getBulletSpeed() {
        return bulletSpeed;
    }

    public Color getParticleColor() {
        return particleColor;
    }

    public double getParticleSize() {
        return particleSize;
    }

    public Particle getRayParticle() {
        return rayParticle;
    }

    public double getParticleSpacing() {
        return particleSpacing;
    }
}

