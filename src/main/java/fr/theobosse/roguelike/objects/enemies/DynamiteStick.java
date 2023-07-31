package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public class DynamiteStick extends Enemy {
    private long FUSE_TIME = 5000L;
    private long FUSE_RANDOMNESS = 1000L;
    private double range;

    public DynamiteStick(ConfigurationSection config) {
        super(config);

        this.range = config.getDouble("range", 5.0);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, Player summoner) {
        Entity entity = super.spawn(loc, game, isBoss, summoner);
        if (!(entity instanceof Item item))
            return entity;

        item.setItemStack(new ItemStack(Material.RED_CANDLE));

        long startTime = System.currentTimeMillis();
        long fuseTime = (long) (FUSE_TIME + GameMath.randomDouble() * FUSE_RANDOMNESS);

        BukkitTask runnable = new BukkitRunnable() {
            @Override
            public void run() {
                World world = item.getLocation().getWorld();
                if (world == null) {
                    this.cancel();
                    return;
                }
                Location particleLoc = item.getLocation().clone().add(new Vector(0, 0.5, 0));
                world.spawnParticle(Particle.LAVA, particleLoc, 2, 0.1, 0.1, 0.1);
                world.spawnParticle(Particle.CRIT, particleLoc, 2, 0, 0, 0);
//                world.spawnParticle(Particle.SMOKE_NORMAL, particleLoc, 2, 0.1, 0.1, 0.1);

                long currentTime = System.currentTimeMillis();
                if (currentTime - startTime > fuseTime) {
                    world.spawnParticle(Particle.EXPLOSION_HUGE, item.getLocation(), 1);
                    world.playSound(item.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

                    for (Entity ent: item.getNearbyEntities(range, range, range)) {
                        if (Enemy.isEnemy(ent)) {
                            Enemy enemy = Enemy.getEnemy(ent);
                            //TODO: less dmg when far
                            //double dmg = getDamage() * Math.max(0, 1 - ent.getLocation().distance(item.getLocation()));
                            double dmg = getDamage();
                            enemy.hurt((Damageable) ent, item, dmg);
                        }
                    }

                    item.remove();
                    this.cancel();
                }

                if (item.isDead()) {
                    this.cancel();
                }
            }
        }.runTaskTimer(RogueLike.instance, 0, 5);

        return item;
    }
}
