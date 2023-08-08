package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.objects.LootCrate;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class RaycastGun extends Gun {
    private final double range;
    private final double rangeRandomness;
    private final Particle rayParticle;

    private final double particleSpacing;

    public RaycastGun(ConfigurationSection section) {
        super(section);

        this.range = section.getDouble("range");
        this.rangeRandomness = section.getDouble("range-randomness");
        this.rayParticle = Particle.valueOf(section.getString("ray-particle", "REDSTONE"));

        this.particleSpacing = section.getDouble("particle-spacing", 0.1f);
    }

    @Override
    public void initLore() {
        super.initLore();
        if (this.rangeRandomness == 0)
            itemLore.add("§9\uD83C\uDFF9 Range: §a" + this.range + "m", 4);
        else
            itemLore.add("§9\uD83C\uDFF9 Range: §a" + (this.range-this.rangeRandomness) + "m §7-§a " + (this.range+this.rangeRandomness) + "m", 4);
    }

    public void shootBullet(Player player, Vector shootDirection) {
        RaycastGun weapon = this;
        World world = player.getWorld();
        double localRange = weapon.getRange() + (Math.random() * 2 - 1) * weapon.getRangeRandomness();

        Location eyeLocation = player.getEyeLocation();

        RayTraceResult rayTraceResult = world.rayTrace(eyeLocation, shootDirection, localRange,
                FluidCollisionMode.NEVER, true, 0.2, (e) -> (
                        (e instanceof Damageable) && (new DataManager(e)).get("type", PersistentDataType.STRING) != null
                )
        );

        if (rayTraceResult != null) {
            Block hitBlock = rayTraceResult.getHitBlock();
            Location hitLocation = rayTraceResult.getHitPosition().toLocation(world);
            if (hitBlock != null) {
                // Hit block
                double hitDistance = eyeLocation.distance(hitLocation);

                if (LootCrate.isLootCrate(hitBlock)) {
                    LootCrate.onShot(hitBlock);
                }

                // Particles
                world.spawnParticle(Particle.BLOCK_DUST, hitLocation, 8, 0, 0, 0,
                        hitBlock.getType().createBlockData());
                Sound hitSound = hitBlock.getBlockData().getSoundGroup().getBreakSound();
                world.playSound(hitLocation, hitSound, 0.5f, 1f);

                // Sounds
                // Offset sound in time to give the feeling that it travelled
//                Bukkit.getScheduler().runTaskLater(RogueLike.instance, () ->
//                        world.playSound(hitLocation, hitSound, 0.5f, 1f), Math.min(3, (int) hitDistance));

            } else if (rayTraceResult.getHitEntity() != null) {
                // Hit entity
                Damageable hitEntity = (Damageable) rayTraceResult.getHitEntity();
                this.onHit(player, hitEntity);

            }
        }

        // Particles
        Location loc = player.getEyeLocation().clone();
        Vector directionToAdd = shootDirection.clone().multiply(particleSpacing);
        double maxDist = (rayTraceResult == null) ?
                localRange : eyeLocation.distance(rayTraceResult.getHitPosition().toLocation(world));
        for (double m = 0.0f; m <= maxDist; m += particleSpacing) {
            loc.add(directionToAdd);
            if (rayParticle.equals(Particle.REDSTONE)) {
                world.spawnParticle(rayParticle, loc, 1, 0, 0, 0, 0.1,
                        new Particle.DustOptions(Color.GRAY, 0.3F));
            } else {
                world.spawnParticle(rayParticle, loc, 1, 0, 0, 0, .01);
            }
        }
    }

    public double getRange() {
        return range;
    }

    public double getRangeRandomness() {
        return rangeRandomness;
    }
}
