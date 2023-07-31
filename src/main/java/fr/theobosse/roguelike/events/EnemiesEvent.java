package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;


public class EnemiesEvent implements Listener {

    @EventHandler
    public void onArrowHit(EntityDamageByEntityEvent event) {
        if (!(event.getCause().equals(EntityDamageEvent.DamageCause.PROJECTILE))) return;

        if (event.getDamager() instanceof Arrow arrow) {
            if (!(arrow.getShooter() instanceof Mob mob)) return;
            if (!(event.getEntity() instanceof Player player)) return;

            DataManager data = new DataManager(mob);
            Enemy enemy = data.getEnemy();

            if (enemy == null) return;
            event.setDamage(enemy.getDamage());
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void enemyDamaged(EntityDamageEvent event) {
        if (event.isCancelled()) return;

        Entity victim = event.getEntity();
        Enemy enemy = Enemy.getEnemy(victim);
        double damage = event.getFinalDamage();

        if (!(victim instanceof Damageable damageable))
            return;
        if (enemy == null)
            return;

        if (event instanceof EntityDamageByEntityEvent entityEvent){
            // Damaged by player in melee combat
            Entity damager = entityEvent.getDamager();

            if (damager instanceof Player player) {
                // Friendly fire
                if (victim instanceof Player) {
                    event.setCancelled(true);
                    return;
                }

                // Victim damaged by player
                ItemStack itemStack = player.getInventory().getItemInMainHand();
                Weapon weapon = Weapon.getWeapon(player);
                DataManager weaponData = Weapon.getWeaponData(player);
                if (weapon == null || weaponData == null) {
                    event.setCancelled(true);
                    return;
                }

                // Don't damage if cooldown still active
                if (player.getCooldown(itemStack.getType()) > 0) {
                    event.setCancelled(true);
                    return;
                }

                weapon.onMeleeAttack(player, victim);
                //event.setDamage(event.getDamage()*(1+(Armor.getPlayerMeleeDamage(player)/100)));
                //damage = event.getFinalDamage();
                damage = event.getDamage() * (1 + (Armor.getPlayerMeleeDamage(player)/100));
            }

            enemy.onHurt(damageable, damager, damage);

        } else if (event.getCause().equals(EntityDamageEvent.DamageCause.CUSTOM)) {
            // Called when a raycast gun shoots a player
            // Do nothing for now
        } else {
            // Natural damage causes
            enemy.onHurt(damageable, null, damage);
        }
        event.setDamage(0);
    }

    @EventHandler
    public void disableCaveSpiderPoison(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player && event.getDamager() instanceof CaveSpider spider))
            return;

        event.setCancelled(true);
        player.damage(event.getDamage());

        Enemy.knockback(spider, player);
    }

    @EventHandler
    public void onEnemyDeath(EntityDeathEvent event) {
        if (!Enemy.isEnemy(event.getEntity())) {
            return;
        }

        event.getDrops().clear();
    }
}
