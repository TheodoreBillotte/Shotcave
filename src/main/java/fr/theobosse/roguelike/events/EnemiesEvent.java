package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.objects.weapons.MeleeWeapon;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.ui.DisplayText;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;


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
            event.setCancelled(true);
            return;
        }

        if (weapon instanceof MeleeWeapon meleeWeapon) {
            player.setCooldown(itemStack.getType(), (int) meleeWeapon.getCooldown());
            meleeWeapon.onAttack();

            if (weapon.getIsFire()) {
                entity.setFireTicks(weapon.getFireLen());
            }
        } else {
            player.setCooldown(itemStack.getType(), Weapon.DEFAULT_MELEE_COOLDOWN);
            // Only melee weapons can hit mobs
            //event.setCancelled(true);
        }

    }

    @EventHandler(priority = EventPriority.LOW)
    public void enemyDamaged(EntityDamageEvent event) {
        if (event.isCancelled()) return;

        double damage = event.getFinalDamage();
        Entity entity = event.getEntity();
        World world = entity.getWorld();

        DataManager entDataManager = new DataManager(entity);
        Enemy enemy = entDataManager.getEnemy();
        Location loc = entity.getLocation();

        if (entDataManager.containsDouble("life") && enemy != null) {
            double life = entDataManager.getDouble("life");
            entDataManager.sub("life", damage);
            entDataManager.setDouble("life", Math.max(0.0, entDataManager.getDouble("life")));
            String name = enemy.getName();
            event.setDamage(0);

            // Summon Armor Stand with damage quantity
            DisplayText.spawnFloatingText(loc, "§c" + Math.round(damage), 1.0,10);

            // Kill
            enemy.updateName(entity);
            if (life - damage <= 0) {
                Enemy.die(entity);
            }

        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void DamageModifiers(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();

        if (!(damager instanceof Player player)) return;

        ItemStack itemStack = player.getInventory().getItemInMainHand();
        Weapon weapon = Weapon.getWeapon(player);
        DataManager weaponData = Weapon.getWeaponData(player);

        if (weapon == null || weaponData == null) {
            return;
        }

        if (player.getCooldown(itemStack.getType()) > 0) {
            event.setCancelled(true);
            return;
        }

        if (weapon instanceof MeleeWeapon meleeWeapon) {
            event.setDamage(event.getDamage()*(1+Armor.getPlayerMeleeDamage(player)/100));
        }
    }

    @EventHandler
    public void disableCaveSpiderPoison(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player && event.getDamager() instanceof CaveSpider spider))
            return;

        event.setCancelled(true);
        player.damage(event.getDamage());

        Location location = spider.getLocation();
        location.setPitch(location.getPitch()-15);
        Vector knockback = location.toVector().subtract( player.getLocation().toVector() );

        player.setVelocity(knockback.normalize().multiply(-1));

    }
}
