package fr.theobosse.roguelike.runnables;

import fr.theobosse.roguelike.game.Enemy;
import fr.theobosse.roguelike.gui.DisplayText;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.scheduler.BukkitRunnable;

public class DespawnMobRunnable extends BukkitRunnable {
    private final Enemy enemy;
    private final Mob e;
    private final ArmorStand as;
    private int mobLifeDurationleft;

    public DespawnMobRunnable(Enemy enemy, Mob e) {
        this.enemy = enemy;
        this.e = e;
        this.mobLifeDurationleft = enemy.getMobLifeDuration();
        this.as = FloatingText.spawnFloatingText(e.getLocation().add(0,.5,0), String.valueOf(mobLifeDurationleft/20), 0.0, 1);
    }

    @Override
    public void run() {
        mobLifeDurationleft -= 1;
        System.out.println(mobLifeDurationleft);

        if (e.isDead() || mobLifeDurationleft <= 0) {
            Enemy.die(e);
            as.remove();
            cancel();
        }

        as.teleport(e.getLocation().add(0,.5,0));
        as.setCustomName(String.format("%03.2f", (float) mobLifeDurationleft / 20));

        if (e.getTarget() == null || e.getTarget().isDead()){
            for (Entity entity : e.getNearbyEntities(10,10,10)) {
                if (entity instanceof LivingEntity && entity != e && enemy.isEntityEnemy(entity)) {
                    e.setTarget((LivingEntity) entity);
                    break;
                }
            }
        }
    }
}
