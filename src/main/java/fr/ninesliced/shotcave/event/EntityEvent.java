package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;


public class EntityEvent implements Listener {

    @EventHandler
    public void onArrowHit(EntityDamageByEntityEvent event) {
        if (!(event.getCause().equals(EntityDamageEvent.DamageCause.PROJECTILE))) return;

        if (event.getDamager() instanceof Arrow arrow) {
            if (!(arrow.getShooter() instanceof Mob mob)) return;
            if (!(event.getEntity() instanceof Player)) return;

            IMobConfig enemyConfig = MobConfigManager.getInstance().getMobConfig(mob);

            if (enemyConfig == null) return;
            event.setDamage(enemyConfig.getDamage());
        }
    }


    @EventHandler(priority = EventPriority.LOWEST)
    public void disableEntityRandomDamages(EntityDamageEvent event) {
        Entity victim = event.getEntity();
        IGameLivingEntity victimGameEnt = GameManager.getInstance().getGameLivingEntity(victim);
        if (victimGameEnt == null)
            return;

        if (event.getCause().equals(EntityDamageEvent.DamageCause.DROWNING) && !victimGameEnt.getMobConfig().canDrown()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void entityDamaged(EntityDamageEvent event) {
        Entity victim = event.getEntity();
        IGameLivingEntity victimGameEnt = GameManager.getInstance().getGameLivingEntity(victim);
        double damage = event.getFinalDamage();

        if (!(victim instanceof Damageable) || victimGameEnt == null)
            return;

        // MELEE ATTACKS
        if (event.getCause().equals(EntityDamageEvent.DamageCause.CUSTOM)) {
            // Called when GameLivingEntity.damage is called manually (for example, a raycast gun shoots a player, etc.)
            // For now, this intentionally does nothing, because when GameLivingEntity.damage is called, it
            // automatically calls onDamage.
            assert true;
        } else if (event instanceof EntityDamageByEntityEvent entityEvent) {
            boolean success = onEntityDamageByEntityEvent(entityEvent, victim, damage);
            if (!success)
                return;
        } else {
            // Other natural damage causes
            if (event.getCause().equals(EntityDamageEvent.DamageCause.FALL) || event.getCause().equals(EntityDamageEvent.DamageCause.SUFFOCATION)) {
                event.setCancelled(true);
                return;
            }
            victimGameEnt.damage(victimGameEnt, damage, DamageReason.NATURAL, null, false);
        }

        event.setDamage(0);
    }

    private boolean onEntityDamageByEntityEvent(EntityDamageByEntityEvent event, Entity victim, double damage) {
        IGameLivingEntity victimGameLivEnt = GameManager.getInstance().getGameLivingEntity(victim);
        IGameLivingEntity damagerGameLivEnt = GameManager.getInstance().getGameLivingEntity(event.getDamager());

        if (!(victim instanceof Damageable)) {
            LoggerUtil.warning("EnemiesEvent.onEntityDamageByEntityEvent: event was called on a non damageable, this is NOT normal!");
            return false;
        }

        if (event.getDamager() instanceof Projectile)
            return true;

        if (victimGameLivEnt == null || damagerGameLivEnt == null)
            return false;

        LivingEntity damager = damagerGameLivEnt.getLivingEntity();

        // Friendly fire
        if (!victimGameLivEnt.isDamageInteractionLegal(damagerGameLivEnt)) {
            event.setCancelled(true);
            return false;
        }

        // Check if damager has a weapon
        IWeaponObject weapon = WeaponConfigManager.getInstance().getWeapon(damagerGameLivEnt);
        if (weapon == null) {
            victimGameLivEnt.damage(damagerGameLivEnt, damage, damager instanceof Player ? DamageReason.MELEE : DamageReason.ENTITY_MELEE, null, false);
            return true;
        }

        // Cancel damage event if cooldown still active
        if (damager instanceof Player player) {
            ItemStack itemStack = player.getInventory().getItemInMainHand();
            if (player.getCooldown(itemStack.getType()) > 0) {
                event.setCancelled(true);
                return false;
            }
            weapon.onMeleeAttack(damagerGameLivEnt, victimGameLivEnt, damage);
        }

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
            knockbackAnyEntity(damageableVictim, damager);
            event.setCancelled(true);
        }
    }

    private void knockbackAnyEntity(Damageable entity, Entity attacker) {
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
        IGameEntity gameEntity = GameManager.getInstance().getGameEntity(event.getEntity());
        if (gameEntity == null)
            return;

        event.getDrops().clear();

        // Show vehicle HP if applicable
        if (gameEntity.getEntity().getVehicle() != null) {
            IGameLivingEntity gameVehicle = GameManager.getInstance().getGameLivingEntity(gameEntity.getEntity().getVehicle());
            if (gameVehicle != null) {
                if (gameVehicle.isKillOnPassengerDeath()) {
                    gameVehicle.kill(null, DamageReason.PASSENGER_DEATH);
                } else {
                    if (!gameVehicle.isShowHealth()) {
                        gameVehicle.setShowHealth(true);
                        gameVehicle.initHPBar();
                    }
                }
            }
        }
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

        IGameLivingEntity witchEnemy = GameManager.getInstance().getGameLivingEntity(witch);
        if (witchEnemy == null)
            return;

        ItemStack itemStack = new ItemStack(Material.SPLASH_POTION);
        Collection<PotionEffect> newEffects = getRandomPotionEffects(potion.getEffects());
        if (!(itemStack.getItemMeta() instanceof PotionMeta potionMeta))
            return;

        for (PotionEffect newEffect: newEffects) {
            potionMeta.addCustomEffect(newEffect, true);
        }

        itemStack.setItemMeta(potionMeta);
        potion.setItem(itemStack);
    }

    private Collection<PotionEffect> getRandomPotionEffects(Collection<PotionEffect> effects) {
        ArrayList<PotionEffect> newEffects = new ArrayList<>();

        for (PotionEffect effect: effects) {
            if (effect.getType().equals(PotionEffectType.POISON)) {
                newEffects.add(new PotionEffect(PotionEffectType.POISON, 20*10, 1));
            } else {
                newEffects.add(effect);
            }
        }

        return newEffects;
    }

    @EventHandler
    public void onShulkerBulletSpawn(EntitySpawnEvent event) {
        if (!(event.getEntity() instanceof ShulkerBullet bullet) ||
                !(bullet.getShooter() instanceof Shulker shulker))
            return;

        IMobConfig enemy = MobConfigManager.getInstance().getMobConfig(shulker);
        if (enemy == null) return;

        DataContainer bulletData = new DataContainer(bullet);
        bullet.setGlowing(true);

        bulletData.setString("type", "projectile");
        bulletData.setBoolean("is-alive", true);
        bulletData.setString("id", enemy.getId());
        bulletData.setDouble("damage", enemy.getDamage());
        bulletData.setBoolean("is-enemy", true);
    }

    @EventHandler
    public void onEnemyDamaged(GameLivingEntityDamagedEvent event) {
        if (event.isCancelled()) return;
        if (event.getReason().equals(DamageReason.NATURAL)) return;

        IGameLivingEntity enemy = event.getLivingEntityDamager();
        if (enemy == null) return;

        if (!(event.getGameLivingEntity().getLivingEntity() instanceof Mob victim))
            return;

        LivingEntity currentTarget = victim.getTarget();

        if (!event.getGameLivingEntity().isDamageInteractionLegal(enemy))
            return;

        if (currentTarget != null) {
            double currTargetDist = currentTarget.getLocation().distance(victim.getLocation());
            double damagerDist = enemy.getLivingEntity().getLocation().distance(victim.getLocation());

            if (damagerDist > currTargetDist) return;
        }

        victim.setTarget(enemy.getLivingEntity());
    }
}
