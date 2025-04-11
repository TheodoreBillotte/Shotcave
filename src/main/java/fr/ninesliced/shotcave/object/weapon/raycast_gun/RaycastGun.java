package fr.ninesliced.shotcave.object.weapon.raycast_gun;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletHitEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletShootEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletTravelEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.module.bullet.GameBulletModule;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.object.weapon.Gun;
import fr.ninesliced.shotcave.object.weapon.bullet.Bullet;
import fr.ninesliced.shotcave.object.weapon.bullet.LaserBullet;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Random;

public class RaycastGun extends Gun {
    public final Particle rayParticle;
    private final double range;
    private final double rangeRandomness;
    private final double particleSpacing;

    private final double bulletSpeed; // In meters per second
    private final double particleSize;
    private final Color particleColor;

    private final double piercing;
    private final double size;

    public RaycastGun(ConfigurationSection section) {
        super(section);

        this.range = section.getDouble("range");
        this.rangeRandomness = section.getDouble("range-randomness");
        this.bulletSpeed = section.getDouble("bullet-speed", 0f);
        this.piercing = section.getDouble("piercing", 1f);
        this.size = section.getDouble("size", 0.2f);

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
        LaserBullet bullet = new LaserBullet(shooter.getGame(), location, shootDirection, this, shooter, (int) getRange());
        GameBulletShootEvent event = new GameBulletShootEvent(bullet);
        Bukkit.getPluginManager().callEvent(event);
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
        Vector directionToAdd = direction.clone().multiply(particleSpacing);
        for (double m = startDist; m <= maxDist; m += particleSpacing) {
            loc.add(directionToAdd);
            spawnParticle(loc);


            GameBulletTravelEvent event = new GameBulletTravelEvent(bullet);
            Bukkit.getPluginManager().callEvent(event);

            VariablesPackage variablesPackage = new VariablesPackage(bullet);
            this.getBulletConfig().getModules(GameBulletModule.class).forEach(module -> module.onTravel(event, variablesPackage));
        }
    }

    public void spawnParticle(Location loc) {
        World world = loc.getWorld();
        assert world != null;
        if (rayParticle.equals(Particle.DUST)) {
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

    public void onRaytraceHit(@Nullable  RayTraceResult blockResult, Location startLoc, IGameEntity shooter, List<RayTraceResult> entityResults, Bullet bullet) {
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

    public double getPiercing() {
        return piercing;
    }

    public double getSize() {
        return size;
    }
}

