package fr.theobosse.roguelike.objects.weapons.raycast_gun;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.objects.LootCrate;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import java.util.function.Predicate;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.MainHand;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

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

    this.rayParticle =
        Particle.valueOf(section.getString("ray-particle", "REDSTONE"));
    this.particleSpacing = section.getDouble("particle-spacing", 0.1f);
    this.particleSize = section.getDouble("particle-size", 0.3f);
    this.particleColor = Color.fromRGB(section.getInt("particle-color.r", 50),
                                       section.getInt("particle-color.g", 50),
                                       section.getInt("particle-color.b", 50));
  }

  @Override
  public void initLore() {
    super.initLore();
    if (this.rangeRandomness == 0)
      itemLore.add(Text.format("weapon.lore.range-single", this.range), 4);
    else
      itemLore.add(Text.format("weapon.lore.range-double",
                               (this.range - this.rangeRandomness),
                               (this.range + this.rangeRandomness)),
                   4);

    if (this.bulletSpeed != 0.0)
      itemLore.add(Text.format("weapon.lore.bullet-speed", this.bulletSpeed),
                   4);
  }

  public void shootBullet(LivingEntity shooter, Vector shootDirection) {
    if (this.bulletSpeed == 0)
      shootInstantBullet(shooter, shootDirection);
    else
      shootTravellingBullet(shooter, shootDirection);
  }

  /**
   * Emulates a bullet that travels gradually through time to its destination.
   *
   * @param shooter         The player that is shooting
   * @param shootDirection The direction to shoot the bullet
   */
  public void shootTravellingBullet(LivingEntity shooter,
                                    Vector shootDirection) {
    Location eyeLocation = shooter.getEyeLocation();

    BukkitRunnable runnable = new RaycastTravellingBullet(
        eyeLocation, shootDirection, getRandomRange(), this, shooter);
    runnable.runTaskTimer(RogueLike.instance, 0, 1);
  }

  /**
   * Emulates a bullet that travels instantly to its destination.
   *
   * @param shooter         The player that is shooting
   * @param shootDirection The direction to shoot the bullet
   */
  // TODO: shootDirection is useless, remove it
  public void shootInstantBullet(LivingEntity shooter, Vector shootDirection) {
    RaycastGun weapon = this;
    World world = shooter.getWorld();
    double localRange = getRandomRange();

    Location eyeLocation = shooter.getEyeLocation();

    Predicate<Entity> hitCondition = getHitCondition(shooter);

    RayTraceResult rayTraceResult =
        world.rayTrace(eyeLocation, shootDirection, localRange,
                       FluidCollisionMode.NEVER, true, 0.2, hitCondition);
    if (rayTraceResult != null)
      onRaytraceHit(rayTraceResult, eyeLocation, shooter);

    // Particles
    Location endLocation = getBulletEndLocation(rayTraceResult, eyeLocation,
                                                shootDirection, localRange);
    double maxDist = (rayTraceResult == null)
                         ? localRange
                         : eyeLocation.distance(endLocation);

    MainHand hand = (shooter instanceof Player player) ? player.getMainHand()
                                                       : MainHand.RIGHT;
    Location startLocation =
        getBulletStartLocation(eyeLocation, shootDirection, hand);
    Vector particleDirection =
        endLocation.toVector().subtract(startLocation.toVector()).normalize();

    spawnParticlesLine(startLocation, particleDirection, maxDist);
  }

  public Location getBulletStartLocation(Location eyeLocation,
                                         Vector shootDirection, MainHand hand) {
    Location upDirection = eyeLocation.clone();
    upDirection.setPitch(eyeLocation.getPitch() - 90);
    // Slightly offset the start position to the right so that it's not in the
    // middle of the view
    Vector rightVector =
        shootDirection.getCrossProduct(upDirection.getDirection());

    Location startLocation = eyeLocation.clone().add(
        rightVector.multiply(0.25 * (hand == MainHand.RIGHT ? 1 : -1)));

    return startLocation;
  }

  public Location getBulletEndLocation(RayTraceResult rayTraceResult,
                                       Location eyeLocation,
                                       Vector shootDirection,
                                       double localRange) {
    return (rayTraceResult == null)
        ? eyeLocation.clone().add(shootDirection.clone().multiply(localRange))
        : rayTraceResult.getHitPosition().toLocation(eyeLocation.getWorld());
  }

  public void spawnParticlesLine(Location startLoc, Vector direction,
                                 double maxDist) {
    spawnParticlesLine(startLoc, direction, maxDist, 0.0);
  }

  public void spawnParticlesLine(Location startLoc, Vector direction,
                                 double maxDist, double startDist) {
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
                          new Particle.DustOptions(this.particleColor,
                                                   (float)this.particleSize));
      //        } else if (rayParticle.equals(Particle.NOTE)) {
      //            world.spawnParticle(rayParticle, loc, 1, 0, 0, 0, 0.1,
      //                    new Particle.);
    } else {
      world.spawnParticle(rayParticle, loc, 1, 0, 0, 0, .01);
    }
  }

  public void onRaytraceHit(RayTraceResult rayTraceResult, Location startLoc,
                            LivingEntity shooter) {
    World world = startLoc.getWorld();
    assert world != null;
    Block hitBlock = rayTraceResult.getHitBlock();
    Location hitLocation = rayTraceResult.getHitPosition().toLocation(world);
    if (hitBlock != null) {
      // Hit block
      double hitDistance = startLoc.distance(hitLocation);

      if (LootCrate.isLootCrate(hitBlock)) {
        LootCrate.onShot(hitBlock);
      }

      // Particles & sounds
      world.spawnParticle(Particle.BLOCK_DUST, hitLocation, 8, 0, 0, 0,
                          hitBlock.getType().createBlockData());
      Sound hitSound = hitBlock.getBlockData().getSoundGroup().getBreakSound();
      world.playSound(hitLocation, hitSound, 0.5f, 1f);

      // Sounds
      // Offset sound in time to give the feeling that it travelled
      //                Bukkit.getScheduler().runTaskLater(RogueLike.instance,
      //                () ->
      //                        world.playSound(hitLocation, hitSound, 0.5f,
      //                        1f), Math.min(3, (int) hitDistance));

    } else if (rayTraceResult.getHitEntity() != null) {
      // Hit entity
      Damageable hitEntity = (Damageable)rayTraceResult.getHitEntity();
      this.onHit(shooter, hitEntity);
    }
  }

  private double getRandomRange() {
    return this.getRange() +
        (Math.random() * 2 - 1) * this.getRangeRandomness();
  }

  public double getRange() { return range; }

  public double getRangeRandomness() { return rangeRandomness; }

  public double getBulletSpeed() { return bulletSpeed; }

  public Color getParticleColor() { return particleColor; }

  public double getParticleSize() { return particleSize; }

  public Particle getRayParticle() { return rayParticle; }

  public double getParticleSpacing() { return particleSpacing; }
}
