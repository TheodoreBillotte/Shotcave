package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.DamageReason;
import fr.theobosse.roguelike.objects.ExtraDamageInfo;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.enemies.WitchEnemy;
import fr.theobosse.roguelike.objects.weapons.MeleeWeapon;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.projectiles.ProjectileSource;

import java.util.Collection;


public class EnemiesEvent implements Listener {
    @EventHandler
    public void onEntityInteract(EntityInteractEvent event) {
        Entity entity = event.getEntity();
    }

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

        DataManager dataManager = new DataManager(event.getEntity());

        Entity victim = event.getEntity();
        Enemy victimEnemy = Enemy.getEnemy(victim);
        double damage = event.getFinalDamage();

        if (!(victim instanceof Damageable damageableVictim))
            return;
        if (victimEnemy == null) {
            return;
        }

        // MELEE ATTACKS
        if (event instanceof EntityDamageByEntityEvent entityEvent) {

            boolean success = onEntityDamageByEntityEvent(entityEvent, victim, damage);
            if (!success)
                return;


        } else if (event.getCause().equals(EntityDamageEvent.DamageCause.CUSTOM)) {
            // Called when Enemy.damage is called manually (for example, a raycast gun shoots a player, etc.)
            // Do nothing for now
            // For the onDamage call, see Enemy.damage

        } else {
            // Natural damage causes
            victimEnemy.onDamage(damageableVictim, null, damage, DamageReason.NATURAL, null, false);
        }

        event.setDamage(0);
    }

    private static boolean onEntityDamageByEntityEvent(EntityDamageByEntityEvent event, Entity victim, double damage) {
        Enemy victimEnemy = Enemy.getEnemy(victim);
        assert victimEnemy != null;

        Damageable damageableVictim = (Damageable) victim;
        Entity damager = event.getDamager();
        Enemy damagerEnemy = Enemy.getEnemy(damager);

        // Friendly fire
        if (!Enemy.isDamageInteractionLegal(damager, victim) ) {
            event.setCancelled(true);
            return false;
        }

        if (damager instanceof Player player) {
            return onEntityDamageByPlayerEvent(event, victim, player);

        } else {
            // Enemy damaged by non-enemy
            victimEnemy.onDamage(damageableVictim, damager, damage, DamageReason.NONPLAYER, null, false);
        }
        return true;
    }

    private static boolean onEntityDamageByPlayerEvent(EntityDamageByEntityEvent entityEvent, Entity victim, Player player) {
        Enemy victimEnemy = Enemy.getEnemy(victim);
        assert victimEnemy != null;

        Damageable damageableVictim = (Damageable) victim;

        double damage;
        // Disable melee attacks from non-weapons
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        Weapon weapon = Weapon.getWeapon(player);
        DataManager weaponData = Weapon.getWeaponData(player);
        if (weapon == null || weaponData == null) {
            entityEvent.setCancelled(true);
            return false;
        }

        // Cancel damage event if cooldown still active
        if (player.getCooldown(itemStack.getType()) > 0) {
            entityEvent.setCancelled(true);
            return false;
        }

        Location damageLocation = GameUtil.raytraceDamageLocation(player, victim);
        DamageReason damageReason = (weapon instanceof MeleeWeapon) ? DamageReason.MELEE : DamageReason.MELEE_WEAK;

        weapon.onMeleeAttack(player, victim);
        damage = weapon.computeExtraDamage(player);

        ExtraDamageInfo damageInfo = victimEnemy.computeExtraDamage(victim, player, damage, damageReason, damageLocation);
        damage = damageInfo.amount();

        victimEnemy.onDamage(
                damageableVictim, player, damage, damageReason, damageLocation, damageInfo.isBonusDamage()
        );

        return true;
    }

    @EventHandler
    public void disableEntityPotionEffects(EntityDamageByEntityEvent event) {
        Entity victim = event.getEntity();
        if (!(victim instanceof Damageable damageableVictim))
            return;

        Entity damager = event.getDamager();
        if (damager instanceof CaveSpider || damager instanceof WitherSkeleton || damager instanceof ShulkerBullet) {
            event.setCancelled(true);
            damageableVictim.damage(event.getDamage());

            Enemy.knockback(damager, victim);
        }
    }


    @EventHandler
    public void disableWitherSkeletonDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player && event.getDamager() instanceof CaveSpider spider))
            return;

        event.setCancelled(true);
        player.damage(event.getDamage());

        Enemy.knockback(spider, player);
    }

    @EventHandler
    public void onEnemyDeath(EntityDeathEvent event) {
        if (!Enemy.isMean(event.getEntity())) {
            return;
        }

        event.getDrops().clear();
    }

    @EventHandler
    public void onSlimeSplit(SlimeSplitEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onBeeEnterNest(EntityEnterBlockEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void modifyWitchPotions(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();
        if (!(projectile instanceof ThrownPotion potion))
            return;
        ProjectileSource projectileSource = potion.getShooter();
        if (!(projectileSource instanceof Witch witch))
            return;
        Enemy enemy = Enemy.getEnemy(witch);
        if (!(enemy instanceof WitchEnemy witchEnemy))
            return;

        Collection<PotionEffect> oldEffects = potion.getEffects();
        Collection<PotionEffect> newEffects = witchEnemy.getCustomPotionEffect(oldEffects);
        ItemStack itemStack = potion.getItem();
        if (!(itemStack.getItemMeta() instanceof PotionMeta potionMeta))
            return;

        potionMeta.clearCustomEffects();
        for (PotionEffect newEffect: newEffects) {
            potionMeta.addCustomEffect(newEffect, true);
        }

        itemStack.setItemMeta(potionMeta);
    }

    @EventHandler
    public void onShulkerBulletSpawn(EntitySpawnEvent event) {
        if (!(event.getEntity() instanceof ShulkerBullet bullet) ||
                !(bullet.getShooter() instanceof Shulker shulker))
            return;

        Enemy enemy = Enemy.getEnemy(shulker);
        if (enemy == null) return;

        DataManager bulletData = new DataManager(bullet);
        bullet.setGlowing(true);

        bulletData.setString("type", "enemy");
        bulletData.setBoolean("is-alive", true);
        bulletData.setString("id", enemy.getId());
        bulletData.setDouble("damage", enemy.getDamage());
        bulletData.setBoolean("is-mean", true);
    }
}
