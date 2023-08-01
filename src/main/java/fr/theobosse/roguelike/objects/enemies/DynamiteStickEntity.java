package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public class DynamiteStickEntity extends Enemy {
    private long fuseTime;
    private long fuseRandomness;
    private double range;

    public DynamiteStickEntity(ConfigurationSection config) {
        super(config);

        this.fuseTime = (long) config.getDouble("fuse-time", 3000);
        this.fuseRandomness = (long) config.getDouble("fuse-randomness", 500);
        this.range = config.getDouble("range", 5.0);
    }

    @Override
    public Entity spawn(Location sourceLoc, Game game, boolean isBoss, Player summoner) {
        Entity entity = super.spawn(sourceLoc, game, isBoss, summoner);
        if (!(entity instanceof ArmorStand armorStand))
            return entity;

        armorStand.setInvisible(true);
        armorStand.setGravity(false);
        armorStand.setInvulnerable(true);
        armorStand.setCustomNameVisible(false);
        assert armorStand.getEquipment() != null;
        armorStand.getEquipment().setHelmet(new ItemStack(Material.RED_CANDLE));

        armorStand.setRotation(summoner.getLocation().getYaw(), armorStand.getLocation().getPitch());
        armorStand.teleport(armorStand.getLocation().clone().add(new Vector(0, -1.75, 0)));
        armorStand.teleport(armorStand.getLocation().add(armorStand.getLocation().getDirection().clone().multiply(0.25)));

        long startTime = System.currentTimeMillis();
        long fuseTime = (long) (this.fuseTime + GameMath.randomDouble() * fuseRandomness);

        World world = armorStand.getLocation().getWorld();
        if (world == null)
            return null;
        world.playSound(sourceLoc, Sound.ENTITY_CREEPER_PRIMED, 1, 1);

        Location particleLoc = sourceLoc.clone().add(new Vector(0, 0.8, 0));

        BukkitTask runnable = new BukkitRunnable() {
            @Override
            public void run() {
                world.spawnParticle(Particle.LAVA, particleLoc, 1, 0.1, 0.1, 0.1);
                world.spawnParticle(Particle.CRIT, particleLoc, 2, 0, 0, 0);
                world.spawnParticle(Particle.SMOKE_NORMAL, particleLoc, 2, 0, 0, 0, 0);
                world.spawnParticle(Particle.FLAME, particleLoc, 1, 0, 0, 0, 0);

                long currentTime = System.currentTimeMillis();
                if (currentTime - startTime > fuseTime) {
                    world.spawnParticle(Particle.EXPLOSION_HUGE, sourceLoc, 1);
                    world.playSound(sourceLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

                    for (Entity ent: armorStand.getNearbyEntities(range, range, range)) {
                        double dmg = getRangeDamage(sourceLoc, ent.getLocation());
                        if (Enemy.isEnemy(ent)) {
                            Enemy enemy = Enemy.getEnemy(ent);
                            enemy.hurt((Damageable) ent, armorStand, dmg);

                        } else if (ent instanceof Player victim) {
                            victim.damage(dmg, armorStand);
                        }
                    }

                    armorStand.remove();
                    this.cancel();
                }

                if (armorStand.isDead()) {
                    this.cancel();
                }
            }
        }.runTaskTimer(RogueLike.instance, 0, 5);

        return armorStand;
    }

    /**
     * Returns the damage an entity should take when hit by the explosion. Full damage is applied if victim is within
     * half the range; otherwise it linearly decreases.
     * @param source The explosion source's location
     * @param victim The victim's location
     * @return The damage that should be applied to the victim
     */
    private double getRangeDamage(Location source, Location victim) {
        double distFac = 1 - (source.distance(victim) / range);
        distFac = GameMath.clamp(distFac * 2, 0.0, 1.0);
        return getDamage() * distFac;
    }
}
