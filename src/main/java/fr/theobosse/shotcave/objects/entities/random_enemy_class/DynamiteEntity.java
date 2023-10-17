package fr.theobosse.shotcave.objects.entities.random_enemy_class;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.objects.Explosion;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Vector3f;

public class DynamiteEntity extends MobConfig {
    private final long fuseTimeMillis;
    private final long fuseRandomnessMillis;
    private final double range;

    public DynamiteEntity(ConfigurationSection config) {
        super(config);

        this.fuseTimeMillis = (long) config.getDouble("fuse-time", 3000);
        this.fuseRandomnessMillis = (long) config.getDouble("fuse-randomness", 500);
        this.range = config.getDouble("range", 5.0);
    }

    @Override
    public Entity spawn(Location baseLoc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Location sourceLoc = GameUtil.findLowestSolidBlock(baseLoc);
        sourceLoc = sourceLoc.clone().add(0, 0.1, 0);

        Entity entity = super.spawn(sourceLoc, game, isBoss, summoner, isImportant);
        if (!(entity instanceof ItemDisplay display))
            return entity;

        display.setGravity(false);
        display.setInvulnerable(true);
        display.setCustomNameVisible(false);
        display.setItemStack(new ItemStack(Material.RED_CANDLE));
        display.setBillboard(Display.Billboard.VERTICAL);

        display.setRotation(summoner.getLocation().getYaw(), display.getLocation().getPitch());
        Transformation transformation = display.getTransformation();
        display.setTransformation(new Transformation(
                new Vector3f(0, 0.6f/2, 0),
                transformation.getLeftRotation(),
                new Vector3f(0.6f, 0.6f, 0.6f),
                transformation.getRightRotation()
        ));
//        display.teleport(display.getLocation().clone().add(new Vector(0, 0.4, 0)));

        long startTime = System.currentTimeMillis();
        long fuseTime = (long) (this.fuseTimeMillis + GameMath.randomDouble() * fuseRandomnessMillis);

        World world = display.getLocation().getWorld();
        if (world == null)
            return null;
        world.playSound(sourceLoc, Sound.ENTITY_CREEPER_PRIMED, 1, 1);

        Location particleLoc = sourceLoc.clone().add(new Vector(0, 0.8, 0));


        new BukkitRunnable() {
            boolean isWhite = false;
            int flashTimer = 0;

            @Override
            public void run() {
                flashTimer++;
                if (flashTimer >= 1) {
                    flashTimer = 0;
                    isWhite = !isWhite;
                    if (isWhite)
                        display.setItemStack(new ItemStack(Material.WHITE_CANDLE));
                    else
                        display.setItemStack(new ItemStack(Material.RED_CANDLE));
                }

                world.spawnParticle(Particle.LAVA, particleLoc, 1, 0.1, 0.1, 0.1);
                world.spawnParticle(Particle.CRIT, particleLoc, 2, 0, 0, 0);
                world.spawnParticle(Particle.SMOKE_NORMAL, particleLoc, 2, 0, 0, 0, 0);
                world.spawnParticle(Particle.FLAME, particleLoc, 1, 0, 0, 0, 0);

                long currentTime = System.currentTimeMillis();
                if (currentTime - startTime > fuseTime) {
                    // Note: since we teleported the armorStand down into the ground, the knockback will not be exact, it's good enough for now
                    Explosion.spawn(entity, range, damage, true);

                    display.remove();
                    this.cancel();
                }

                if (display.isDead()) {
                    this.cancel();
                }
            }
        }.runTaskTimer(Shotcave.instance, 0, 5);

        return display;
    }


    public double getRange() {
        return range;
    }

    public long getFuseRandomnessMillis() {
        return fuseRandomnessMillis;
    }

    public long getFuseTimeMillis() {
        return fuseTimeMillis;
    }
}
