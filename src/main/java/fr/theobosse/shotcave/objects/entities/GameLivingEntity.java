package fr.theobosse.shotcave.objects.entities;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamageGameLivingEntityEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerDamageGameEntityEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerKillGameLivingEntityEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.IGameDifficulty;
import fr.theobosse.shotcave.api.loots.ILootTableManager;
import fr.theobosse.shotcave.api.objects.DamageReason;
import fr.theobosse.shotcave.api.objects.ExtraDamageInfo;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.errors.NotAGameLivingEntityException;
import fr.theobosse.shotcave.api.manager.EntityManager;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.objects.Explosion;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import fr.theobosse.shotcave.ui.UIManager;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.List;
import java.util.Objects;

import static fr.theobosse.shotcave.configs.MobConfig.FIRE_TYPE_FROST_DAMAGE_MULTIPLIER;
import static fr.theobosse.shotcave.configs.MobConfig.HEADSHOT_MULTIPLIER;

public class GameLivingEntity extends GameEntity implements IGameLivingEntity {
    private final LivingEntity livingEntity;

    public GameLivingEntity(Entity entity) throws NotAGameEntityException {
        super(entity);

        if (!(entity instanceof LivingEntity livingEntity))
            throw new NotAGameLivingEntityException("Entity " + entity.getName() + " (" + entity.getType() + ") is not a living entity");
        if (mobConfig.getMaxHealth() == -1)
            throw new NotAGameLivingEntityException("Mob hp property is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");
        this.livingEntity = livingEntity;
    }

    @Override
    public double getSpeed() {
        return mobConfig.getSpeed();
    }

    @Override
    public int getDamage() {
        return mobConfig.getDamage();
    }

    @Override
    public double getMaxHealth() {
        return mobConfig.getMaxHealth();
    }

    @Override
    public double getKnockback() {
        return mobConfig.getKnockback();
    }

    @Override
    public boolean isShowHP() {
        return mobConfig.isShowHP();
    }

    @Override
    public boolean isFrozen() {
        return data.containsBoolean("is-frozen") && data.getBoolean("is-frozen");
    }

    @Override
    public boolean isPetrolled() {
        return data.containsBoolean("is-petrolled") && data.getBoolean("is-petrolled");
    }

    @Override
    public ILootTableManager getLootTableManager() {
        return mobConfig.getLootTableManager();
    }

    @Override
    public Particle getParticle() {
        return mobConfig.getParticle();
    }

    @Override
    public void setBaseSpeed() {
        setSpeed(mobConfig.getSpeed());
    }

    @Override
    public void setSpeed(double speed) {
        if (!(entity instanceof Mob mob))
            return;

        IGameDifficulty difficulty = game == null ? null : game.getStructure().getDifficulty();

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED);
        if (attribute != null)
            attribute.setBaseValue((speed * 0.2) + (difficulty == null ? 0 : (speed * 0.2 * difficulty.getSpeedMultiplier() * game.getCurrentLevel())));
        else
            LoggerUtil.warning("Enemy.setBaseSpeed: no movement speed attribute is present");
    }

    @Override
    public void setPetrolled(boolean petrolled) {

    }

    @Override
    public void setFrozen(boolean iced) {
        data.setBoolean("is-frozen", iced);
    }

    @Override
    public void setHealth(double health) {
        data.setDouble("life", health);
    }

    @Override
    public void addHealth(double health) {
        double currentHealth = getHealth();
        setHealth(Math.min(currentHealth + health, getMaxHealth()));
    }

    @Override
    public void subHealth(double health) {
        double currentHealth = getHealth();
        setHealth(Math.max(currentHealth - health, 0));
    }

    @Override
    public boolean kill() {
        if (entity.isDead()) return false;

        DataManager data = new DataManager(entity);
        if (!data.containsBoolean("is-alive") || !data.getBoolean("is-alive"))
            return false;

        if (entity instanceof Tameable tameable) {
            tameable.setOwner(null);
        }

        if (entity instanceof Damageable) {
            ((Damageable) entity).setHealth(0.0);
        } else {
            entity.remove();
        }

        data.setBoolean("is-alive", false);
        Location loc = entity.getLocation();

        List<Item> loots = getLootTableManager().dropRandomItems(entity.getLocation().add(.5, 0, .5));
        for (Item item : loots)
            item.setVelocity(new Vector(0, 0, 0));

        if (data.containsString("game")) {
            IGame game = GameManager.getGame(data.getString("game"));
            if (game != null) {
                game.getEntities().removeIf(e -> e.getUniqueId().equals(entity.getUniqueId()) || e.isDead());
                game.getEntities().addAll(loots);

                if (data.containsBoolean("is-boss") && data.getBoolean("is-boss"))
                    game.setBoss(null);

                if (data.containsBoolean("is-important") && data.getBoolean("is-important"))
                    game.subRemainingMobs(1);

                spawnDeathMobs(loc, data.containsBoolean("is-important") && data.getBoolean("is-important"), game);
            }
        } else
            spawnDeathMobs(loc, false, null);
        return true;
    }

    @Override
    public void damage(@Nullable Entity attacker, double amount, DamageReason reason) {
        damage(attacker, amount, reason, null);
    }

    private void spawnDeathMobs(Location loc, boolean isImportant, IGame game) {
        if (!mobConfig.doDeathSpawn()) return;
        int spawnAmount = GameMath.randint(mobConfig.getMinEnemyDeathSpawn(), mobConfig.getMaxEnemyDeathSpawn());
        for (int i = 0; i < spawnAmount; i++)
            mobConfig.getEnemyDeathSpawn().spawn(loc.clone().add(GameMath.randomDouble() * 0.1, 0, GameMath.randomDouble() * 0.1), game, false, null, isImportant);
    }

    @Override
    public boolean isDamageInteractionLegal(@Nullable Entity attacker) {
        return isDamageInteractionLegal(attacker, null);
    }

    @Override
    public boolean isDamageInteractionLegal(@Nullable Entity attacker, @Nullable Location hitLocation) {
        if (attacker == null)
            return true;

        if (!(entity instanceof Damageable || entity instanceof Projectile) || !isAlive() ||
                (attacker instanceof Player player && Weapon.getWeapon(player) == null))
            return false;

        if (hitLocation != null) {
            if (mobConfig.requiresHeadshot() && !checkHeadshot(hitLocation))
                return false;
        }

        return isAlly(attacker) != isAlly();
    }

    @Override
    public boolean checkHeadshot(Location hitLocation) {
        if (!mobConfig.isHeadshottable() || hitLocation == null)
            return false;
        if (entity instanceof LivingEntity livingEntity) {
            double y = livingEntity.getEyeLocation().getY();
            return (hitLocation.getY() - 0.25 <= y && y <= hitLocation.getY() + 0.25);
        }
        return false;
    }

    @Override
    public boolean isAlly() {
        return (entity instanceof Player || !isEnemy());
    }

    @Override
    public boolean isAlly(Entity entity) {
        if (entity instanceof Player)
            return true;
        DataManager data = new DataManager(entity);
        return data.containsBoolean("is-ally") && data.getBoolean("is-ally");
    }

    @Override
    public void knockback(@NotNull Entity attacker) {
        knockback(attacker, mobConfig.getKnockback());
    }

    @Override
    public void knockback(Entity attacker, double multiplier) {
        Location attackerLoc = attacker.getLocation();
        //attackerLoc.setPitch(attackerLoc.getPitch() + 15);

        Vector knockback = attackerLoc.toVector().subtract(entity.getLocation().toVector());
        entity.setVelocity(knockback.normalize().multiply(-1 * multiplier));
    }

    @Override
    public void damage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation) {
        if (!isDamageInteractionLegal(attacker, damageLocation))
            return;

        Damageable damageable = (Damageable) entity;
        ExtraDamageInfo damageInfo = this.computeExtraDamage(attacker, amount, reason, damageLocation);
        amount = damageInfo.amount();

        damageable.damage(amount);
        damageable.setLastDamageCause(new EntityDamageEvent(damageable, EntityDamageEvent.DamageCause.CUSTOM, amount));
        damage(attacker, amount, reason, damageLocation, damageInfo.isBonusDamage());
    }

    @Override
    public void damage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage) {
        Location loc = entity.getLocation();

        if (!data.containsDouble("life")) {
            LoggerUtil.warning("Enemy.onHurt: attempt to call onHurt of entity with no 'life' data");
            return;
        }

        IGamePlayer gamePlayer = null;
        IGameEntity enemy = null;
        if (attacker instanceof Player player) {
            gamePlayer = GameManager.getGamePlayer(player);

            if (gamePlayer != null) {
                // Call game player damage entity event
                GamePlayerDamageGameEntityEvent event = new GamePlayerDamageGameEntityEvent(gamePlayer, reason, this, amount);
                Bukkit.getPluginManager().callEvent(event);
                if (event.isCancelled()) return;
            }
        } else {
            enemy = EntityManager.getGameEntity(attacker);
            if (enemy instanceof IGameLivingEntity livingEnemy) {
                // Call entity damage entity event
                GameLivingEntityDamageGameLivingEntityEvent event = new GameLivingEntityDamageGameLivingEntityEvent(this, livingEnemy, amount);
                Bukkit.getPluginManager().callEvent(event);
                if (event.isCancelled()) return;
            }
        }

        // Call the game entity damaged event
        GameLivingEntityDamagedEvent event = new GameLivingEntityDamagedEvent(this, gamePlayer,
                enemy instanceof IGameLivingEntity ? (IGameLivingEntity) enemy : null, reason, amount);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        if (attacker != null)
            knockback(attacker);

        // Subtract life
        subHealth(amount);

        String floatingTextPrefix = "§c";
        if (isBonusDamage) {
            Location ptcLoc = damageLocation == null ? entity.getLocation().clone().add(0, entity.getHeight(), 0) : damageLocation;
            entity.getWorld().spawnParticle(Particle.CRIT, ptcLoc, 12, 0, 0, 0, 0.4);
            floatingTextPrefix = "§l§6";
        }

        // Summon invisible Armor Stand with damage quantity
        DisplayText.spawnFloatingText(loc, floatingTextPrefix + Math.round(amount), 1.0, 10);

        // Kill
        this.updateName();
        if (getHealth() <= 0) {
            kill();

            // Call the death event
            GameLivingEntityDeathEvent deathEvent = new GameLivingEntityDeathEvent(this, gamePlayer);
            Bukkit.getPluginManager().callEvent(deathEvent);

            if (gamePlayer != null) {
                // Call the kill event
                GamePlayerKillGameLivingEntityEvent killEvent = new GamePlayerKillGameLivingEntityEvent(gamePlayer, this);
                Bukkit.getPluginManager().callEvent(killEvent);
            }
        }

        // Effect interactions TODO: create an effect system
        if (entity.getFireTicks() > 0 && isPetrolled()) {
            setPetrolled(false);
            entity.setVelocity(entity.getVelocity().clone().add(new Vector(GameMath.randomDouble() * 2, 2, GameMath.randomDouble() * 2)));
            Explosion.spawn(entity.getLocation(), 5, 20, true);
        }

        // Sounds
        if (attacker instanceof Player player && (reason == DamageReason.RAYCAST || reason == DamageReason.PROJECTILE)) {
            float hitSoundPitch = 1.0f;
            if (isBonusDamage) hitSoundPitch = 1.4f;
            player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, hitSoundPitch);
        }
    }

    @Override
    public ExtraDamageInfo computeExtraDamage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation) {
        boolean isBonusDamage = false;
        if (!mobConfig.requiresHeadshot() && this.checkHeadshot(damageLocation)) {
            amount *= HEADSHOT_MULTIPLIER;
            isBonusDamage = true;
        }

        if (reason == DamageReason.FROST && mobConfig.isFireType()) {
            amount *= FIRE_TYPE_FROST_DAMAGE_MULTIPLIER;
            isBonusDamage = true;
        }

        // TODO: deal more ice damage to fire type enemies
        return new ExtraDamageInfo(amount, isBonusDamage);
    }

    @Override
    public void updateName() {
        entity.setCustomNameVisible(isShowHP());
        if (!isShowHP())
            return;

        double life = getHealth();
        int lifeInt = (int) Math.ceil(life);
        entity.setCustomName(Text.format("ui.health-bar",
                (isEnemy() ? "§r" : "§a") + lifeInt,
                UIManager.getBar(
                        (int) Math.round(life), (int) life,
                        GameMath.clamp((int) (life / 4), 5, 50),
                        (life <= life * 0.2) ? "§c" : (isEnemy() ? "§r" : "§a")
                )
        ));

    }

    @Override
    public void applyIceEffect(Weapon weapon) {
        if (!(entity instanceof LivingEntity entity))
            return;

        long startTime = System.currentTimeMillis();
        int iceLenTicks = weapon.getIceLen();
        long iceLenMillis = (long) weapon.getIceLen() * 50; // 50 == 1000 / 20

        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, iceLenTicks, 3, true, false));

        if (isFrozen())
            return;
        setFrozen(true);

        ArmorStand armorStand = DisplayText.spawnFollowingText(
                entity,
                new Vector3d(0, entity.getHeight() - 1.9, 0),
                "",
                (stand) -> {
                    stand.setGravity(false);
                    Objects.requireNonNull(stand.getEquipment()).setHelmet(new ItemStack(Material.ICE));
                    stand.setRotation(entity.getLocation().getYaw(), entity.getLocation().getPitch());
                }
        );

        if (armorStand == null)
            return;

        new BukkitRunnable() {
            @Override
            public void run() {
                if (entity.isDead()) {
                    this.cancel();
                    return;
                }
                long timeRun = System.currentTimeMillis() - startTime;
                if (timeRun >= iceLenMillis) {
                    this.cancel();
                    setFrozen(false);
                    armorStand.remove();
                    entity.removePotionEffect(PotionEffectType.SLOW);
                    return;
                }

                damage(entity, 1, DamageReason.FROST);
                entity.getWorld().spawnParticle(Particle.SNOWFLAKE, entity.getLocation().clone().add(0, entity.getHeight() / 2, 0), 7, 0.25, entity.getHeight() / 2, 0.25, 0);
            }
        }.runTaskTimer(Shotcave.instance, 0, 10);
    }

    @Override
    public void applyPetrolEffect(Weapon weapon) {
        if (!(entity instanceof LivingEntity entity))
            return;

        long startTime = System.currentTimeMillis();
        int iceLenTicks = weapon.getPetrolLen();
        long iceLenMillis = (long) weapon.getPetrolLen() * 50; // 50 == 1000 / 20

        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, iceLenTicks, 1, true, false));

        if (isPetrolled())
            return;
        setPetrolled(true);

        // Remove target
        if (entity instanceof Mob mob && mob.getTarget() != null)
            mob.setTarget(null);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (entity.isDead()) {
                    this.cancel();
                    return;
                }
                long timeRun = System.currentTimeMillis() - startTime;
                if (timeRun >= iceLenMillis || !isPetrolled()) {
                    this.cancel();
                    setPetrolled(false);
                    entity.removePotionEffect(PotionEffectType.SLOW);
                    return;
                }

                entity.getWorld().spawnParticle(Particle.SQUID_INK, entity.getLocation().add(0, entity.getHeight() / 2, 0), 7, 0.25, entity.getHeight() / 2, 0.25, 0);
            }
        }.runTaskTimer(Shotcave.instance, 0, 5);
    }

    @Override
    public double getHealth() {
        return data.getDouble("life");
    }

    @Override
    public LivingEntity getLivingEntity() {
        return livingEntity;
    }
}
