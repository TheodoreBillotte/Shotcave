package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.objects.weapons.MeleeWeapon;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;


public class EnemiesEvent implements Listener {

    @EventHandler
    public void onArrowHit(EntityDamageByEntityEvent event){
        if (!(event.getCause().equals(EntityDamageEvent.DamageCause.PROJECTILE))) return;

        if (event.getDamager() instanceof Arrow arrow) {
            if (!(arrow.getShooter() instanceof Mob mob)) return;
            if (!(event.getEntity() instanceof Player)) return;
            Player player = (Player) event.getEntity();

            DataManager data = new DataManager(mob);
            Enemy enemy = data.getEnemy();

            if (enemy == null) return;
            event.setDamage(enemy.getDamage());
        }
    }

    @EventHandler
    public void damagedByPlayer(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();
        if (!(damager instanceof Player player)) return;

        Entity entity = event.getEntity();
        if (entity instanceof Player) {
            // friendly fire
            event.setCancelled(true);
            return;
        }
        ItemStack itemStack = player.getInventory().getItemInMainHand();

        Weapon weapon = Weapon.getWeapon(player);
        DataManager weaponData = Weapon.getWeaponData(player);
        if (weapon == null || weaponData == null) {
            return;
        }

        if (player.getCooldown(itemStack.getType()) > 0) {
            // Don't damage if cooldown still active
            event.setCancelled(true);
            return;
        }

        weapon.onMeleeAttack(player, entity);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void enemyDamaged(EntityDamageEvent event) {
        if (event.isCancelled()) return;

        double damage = event.getFinalDamage();
        Entity entity = event.getEntity();

        Enemy enemy = Enemy.getEnemy(entity);

        if (!(entity instanceof Damageable damageable))
            return;
        if (enemy == null)
            return;

        boolean success = enemy.onHurt(damageable, null, damage);
        if (success) {
            event.setDamage(0);
        }
    }

    @EventHandler
    public void disableCaveSpiderPoison(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player && event.getDamager() instanceof CaveSpider spider))
            return;

        event.setCancelled(true);
        player.damage(event.getDamage());

        Enemy.knockback(spider, player);
    }
}
