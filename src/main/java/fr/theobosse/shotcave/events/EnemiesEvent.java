package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.manager.EntityManager;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.api.objects.ExtraDamageInfo;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.entities.GameLivingEntity;
import fr.theobosse.shotcave.objects.weapons.MeleeWeapon;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.api.manager.DataContainer;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;


public class EnemiesEvent implements Listener {

    @EventHandler
    public void onArrowHit(EntityDamageByEntityEvent event) {
        if (!(event.getCause().equals(EntityDamageEvent.DamageCause.PROJECTILE))) return;

        if (event.getDamager() instanceof Arrow arrow) {
            if (!(arrow.getShooter() instanceof Mob mob)) return;
            if (!(event.getEntity() instanceof Player)) return;

            DataContainer data = new DataContainer(mob);
            MobConfig enemy = data.getEnemy();

            if (enemy == null) return;
            event.setDamage(enemy.getDamage());
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void enemyDamaged(EntityDamageEvent event) {
        if (event.isCancelled()) return;

        Entity victim = event.getEntity();
        IGameEntity victimEnemy = EntityManager.getGameEntity(victim);
        double damage = event.getFinalDamage();

        if (!(victim instanceof Damageable damageableVictim) || !(victimEnemy instanceof GameLivingEntity livingVictim))
            return;

        // MELEE ATTACKS
        if (event instanceof EntityDamageByEntityEvent entityEvent) {
            boolean success = onEntityDamageByEntityEvent(entityEvent, victim, damage);
            if (!success)
                return;


        } else if (event.getCause().equals(EntityDamageEvent.DamageCause.CUSTOM)) {
            // Called when Enemy.damage is called manually (for example, a raycast gun shoots a player, etc.)
            // For now, this intentionally does nothing.
            // For the onDamage call, see Enemy.damage
            assert true;
        } else {
            // Other natural damage causes
            livingVictim.damage(damageableVictim, damage, DamageReason.NATURAL, null, false);
        }

        event.setDamage(0);
    }

    private static boolean onEntityDamageByEntityEvent(EntityDamageByEntityEvent event, Entity victim, double damage) {
        IGameEntity victimEnemy = EntityManager.getGameEntity(victim);
        Entity damager = event.getDamager();

        if (!(victimEnemy instanceof GameLivingEntity livingVictim))
            return false;

        // Friendly fire
        if (!livingVictim.isDamageInteractionLegal(damager) ) {
            event.setCancelled(true);
            return false;
        }

        if (damager instanceof Player player) {
            return onEntityDamageByPlayerEvent(event, victim, player);

        } else {
            // Enemy damaged by non-enemy
            livingVictim.damage(damager, damage, DamageReason.NONPLAYER, null, false);
        }
        return true;
    }

    private static boolean onEntityDamageByPlayerEvent(EntityDamageByEntityEvent entityEvent, Entity victim, Player player) {
        IGameEntity victimEnemy = EntityManager.getGameEntity(victim);
        if (!(victimEnemy instanceof GameLivingEntity livingVictim))
            return false;

        double damage;
        // Disable melee attacks from non-weapons
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        Weapon weapon = WeaponConfigManager.getWeapon(player);
        DataContainer weaponData = WeaponConfigManager.getWeaponData(player);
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

        ExtraDamageInfo damageInfo = livingVictim.computeExtraDamage(player, damage, damageReason, damageLocation);
        damage = damageInfo.amount();

        livingVictim.damage(player, damage, damageReason, damageLocation, damageInfo.isBonusDamage());

        return true;
    }

    @EventHandler
    public void disableEntityPotionEffects(EntityDamageByEntityEvent event) {
        Entity victim = event.getEntity();
        if (!(victim instanceof Damageable damageableVictim))
            return;

        Entity damager = event.getDamager();
        if (damager instanceof CaveSpider || damager instanceof WitherSkeleton ||
                damager instanceof ShulkerBullet || damager instanceof Bee) {
            damageableVictim.damage(event.getDamage());
            knockBackAnyEntity(damageableVictim, damager);
            event.setCancelled(true);
        }
    }

    private void knockBackAnyEntity(Damageable entity, Entity attacker) {
        Location attackerLoc = attacker.getLocation();
        Location entityLoc = entity.getLocation();

        Vector knockback = entityLoc.toVector().subtract(attackerLoc.toVector()).normalize().multiply(.3);
        try {
            entity.setVelocity(knockback);
        } catch (IllegalArgumentException ignored) {
        }
    }

    @EventHandler
    public void onEnemyDeath(EntityDeathEvent event) {
        IGameEntity enemy = EntityManager.getGameEntity(event.getEntity());
        if (enemy == null)
            return;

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

//    @EventHandler
//    public void modifyWitchPotions(ProjectileLaunchEvent event) {
//        Projectile projectile = event.getEntity();
//        if (!(projectile instanceof ThrownPotion potion))
//            return;
//        ProjectileSource projectileSource = potion.getShooter();
//        if (!(projectileSource instanceof Witch witch))
//            return;
//        MobConfig enemy = MobConfig.getConfigEntity(witch);
//        if (!(enemy instanceof WitchEnemy witchEnemy))
//            return;
//
//        ItemStack itemStack = new ItemStack(Material.SPLASH_POTION);
//        Collection<PotionEffect> newEffects = witchEnemy.getRandomPotionEffects(potion.getEffects());
//        if (!(itemStack.getItemMeta() instanceof PotionMeta potionMeta))
//            return;
//
//        for (PotionEffect newEffect: newEffects) {
//            potionMeta.addCustomEffect(newEffect, true);
//        }
//
//        itemStack.setItemMeta(potionMeta);
//        potion.setItem(itemStack);
//    }

    @EventHandler
    public void onShulkerBulletSpawn(EntitySpawnEvent event) {
        if (!(event.getEntity() instanceof ShulkerBullet bullet) ||
                !(bullet.getShooter() instanceof Shulker shulker))
            return;

        MobConfig enemy = MobConfigManager.getConfigEntity(shulker);
        if (enemy == null) return;

        DataContainer bulletData = new DataContainer(bullet);
        bullet.setGlowing(true);

        bulletData.setString("type", "enemy");
        bulletData.setBoolean("is-alive", true);
        bulletData.setString("id", enemy.getId());
        bulletData.setDouble("damage", enemy.getDamage());
        bulletData.setBoolean("is-enemy", true);
    }
}
