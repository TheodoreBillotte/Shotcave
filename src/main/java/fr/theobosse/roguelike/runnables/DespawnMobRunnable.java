package fr.theobosse.roguelike.runnables;

import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.ui.DisplayText;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.scheduler.BukkitRunnable;

public class DespawnMobRunnable extends BukkitRunnable {
    private final Enemy enemy;
    private final Mob mob;
    private final ArmorStand as;
    private int mobLifeDurationleft;

    public DespawnMobRunnable(Enemy enemy, Mob mob) {
        this.enemy = enemy;
        this.mob = mob;
        this.mobLifeDurationleft = enemy.getMobLifeDuration();
        this.as = DisplayText.spawnFloatingText(mob.getLocation().add(0,.5,0), String.valueOf(mobLifeDurationleft / 20), 0.0);
    }

    @Override
    public void run() {
        mobLifeDurationleft -= 1;

        if (mob.isDead() || mobLifeDurationleft <= 0) {
            Enemy.die(mob);
            as.remove();
            cancel();
        }

        as.teleport(mob.getLocation().add(0,.5,0));
        as.setCustomName(String.format("%03.2f", (float) mobLifeDurationleft / 20));

        if (mob.getTarget() == null || mob.getTarget().isDead()){
            for (Entity entity : mob.getNearbyEntities(10,10,10)) {
                if (entity instanceof LivingEntity && entity != mob && enemy.isEntityEnemy(entity)) {
                    mob.setTarget((LivingEntity) entity);
                    break;
                }
            }
        }
    }
}
