package fr.theobosse.shotcave.objects.enemies;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.entities.IEnemy;
import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamageLivingEntityEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerDamageGameEntityEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerKillGameLivingEntityEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.IGameDifficulty;
import fr.theobosse.shotcave.api.objects.DamageReason;
import fr.theobosse.shotcave.api.objects.ExtraDamageInfo;
import fr.theobosse.shotcave.loot.LootTableManager;
import fr.theobosse.shotcave.manager.GameManager;
import fr.theobosse.shotcave.objects.Armor;
import fr.theobosse.shotcave.objects.Explosion;
import fr.theobosse.shotcave.objects.enemies.boss.BeeQueen;
import fr.theobosse.shotcave.objects.enemies.boss.Broodmother;
import fr.theobosse.shotcave.objects.enemies.boss.BurningSkeleton;
import fr.theobosse.shotcave.objects.enemies.boss.SporeBoss;
import fr.theobosse.shotcave.objects.enemies.effectcloud.CustomEffectCloud;
import fr.theobosse.shotcave.objects.enemies.effectcloud.HoneyPatch;
import fr.theobosse.shotcave.objects.enemies.spider.BabySpider;
import fr.theobosse.shotcave.objects.enemies.spider.MotherSpider;
import fr.theobosse.shotcave.objects.enemies.zombie.MushroomGuy;
import fr.theobosse.shotcave.objects.enemies.zombie.TNTZombie;
import fr.theobosse.shotcave.objects.weapons.Gun;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.tools.*;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import fr.theobosse.shotcave.ui.UIManager;
import org.apache.commons.lang.NotImplementedException;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;
import org.joml.Vector3d;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * "Abstract" class for an enemy. Does not store value for a specific entity, but rather generic data about a
 * type of enemy. For data specific to an entity, use a DataManager.
 */
public abstract class Enemy implements IEnemy {
    public static final double HEADSHOT_MULTIPLIER = 1.5;
    private static final double FIRE_TYPE_FROST_DAMAGE_MULTIPLIER = 2;

    public static HashMap<String, Enemy> enemies = new HashMap<>();
    public final int damage;
    private final double life;
    private final boolean isInvulnerable;
    private final double speed;
    private final String name;
    private final String id;
    private final EntityType entityType;
    private final ConfigurationSection section;
    private final boolean isMean;
    private final boolean isBaby;
    private final boolean isInvisible;
    private final int lifespan;
    private final LootTableManager lootTableManager;
    private final double knockback;
    private final Particle particle;
    private final String passengerId;
    private final boolean showHP;

    // Spawn entities after death
    private boolean doDeathSpawn;
    private Enemy enemyDeathSpawn;
    private int minEnemyDeathSpawn;
    private int maxEnemyDeathSpawn;
    private final double range;
    private final boolean isHeadshottable;
    private final boolean isSilent;
    private final boolean requiresHeadshot;
    private final double headSize;
    private final int size;
    private final boolean isFireType;
    private final boolean hasSaddle;

    public Enemy(ConfigurationSection config) {
        Particle particleValue;
        this.section = config;

        this.id = config.getCurrentPath();
        this.name = Text.get("enemy." + this.id);
        this.entityType = EntityType.valueOf(config.getString("entity-type", "PIG"));

        this.isMean = config.getBoolean("is-mean", true);

        this.life = config.getInt("hp", 10);
        this.lifespan = config.getInt("mob-life-duration", -1);
        this.damage = config.getInt("damage", 1);
        this.speed = config.getDouble("speed", 1.0);
        this.knockback = config.getDouble("knockback", .4);
        this.range = config.getDouble("range", 30.0);

        this.isInvulnerable = config.getBoolean("is-invulnerable", false);
        this.isBaby = config.getBoolean("is-baby", false);
        this.isInvisible = config.getBoolean("is-invisible", false);
        this.isSilent = config.getBoolean("is-silent", false);
        this.isFireType = config.getBoolean("is-fire-type", false);
        this.hasSaddle = config.getBoolean("has-saddle", false);

        this.passengerId = config.getString("passenger", null);

        this.isHeadshottable = config.getBoolean("is-headshottable", false);
        this.requiresHeadshot = config.getBoolean("requires-headshot", false);
        this.headSize = config.getDouble("head-size", 0.25);

        try {
            particleValue = Particle.valueOf(config.getString("particle", "null"));
        } catch (IllegalArgumentException ignored) {
            particleValue = null;
        }

        this.particle = particleValue;
        this.showHP = config.getBoolean("show-hp", true);

        this.size = config.getInt("size", 1);

        if (config.contains("loot-id")) {
            ConfigurationSection lootConfig = LootTableManager.getLootTableConfigById(config.getString("loot-id"));
            assert lootConfig != null;
            this.lootTableManager = new LootTableManager(lootConfig);

        } else {
//            DebugUtil.warning("Enemy.<init>: enemy '" + this.id + "' doesn't have loot-id property, defaulting " +
//                    "to empty loot table. Please provide a loot table in mobs.yml");
            this.lootTableManager = new LootTableManager();
        }

        this.doDeathSpawn = false;
        ConfigurationSection deathSpawnConfig = config.getConfigurationSection("death-spawn");
        if (config.contains("death-spawn") && deathSpawnConfig != null) {
            this.enemyDeathSpawn = Enemy.getEnemy(deathSpawnConfig.getString("enemy-id"));
            if (this.enemyDeathSpawn == null) {
                DebugUtil.warning("Enemy.<init>: no enemy with id '" + deathSpawnConfig.getString("enemy-id") + "' in death-spawn.enemy-id for enemy '" + this.id + "'");
            }
            Vector2i amountRange = ConfigUtils.getRange(deathSpawnConfig, "amount");
            this.minEnemyDeathSpawn = amountRange.x;
            this.maxEnemyDeathSpawn = amountRange.y;
            this.doDeathSpawn = true;
        }
    }

    public static Enemy getEnemy(String id) {
        if (!enemies.containsKey(id))
            return null;
        return enemies.get(id);
    }

    @Nullable
    public static Enemy getEnemy(Entity entity) {
        if (entity == null)
            return null;
        DataManager dataManager = new DataManager(entity);
        if (!(dataManager.containsString("type") && dataManager.getString("type").equals("enemy"))) {
            return null;
        }
        return getEnemy(dataManager.getString("id"));
    }

    public static void load() {
        YamlConfiguration config = Configs.getConfig("mobs");
        if (config == null) {
            DebugUtil.warning("Enemy.load: mobs.yml not found");
            return;
        }
        enemies.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection enemyConfig = Objects.requireNonNull(config.getConfigurationSection(id));
            Enemy enemy;

            switch (enemyConfig.getString("enemy-class", "Enemy")) {
                case "Enemy" ->           enemy = new MobEnemy(enemyConfig);
                case "BabySpider" ->      enemy = new BabySpider(enemyConfig);
                case "MotherSpider" ->    enemy = new MotherSpider(enemyConfig);
                case "Broodmother" ->     enemy = new Broodmother(enemyConfig);
                case "SporeBoss" ->       enemy = new SporeBoss(enemyConfig);
                case "DynamiteEntity" ->  enemy = new DynamiteEntity(enemyConfig);
                case "TNTZombie" ->       enemy = new TNTZombie(enemyConfig);
                case "BurningSkeleton" -> enemy = new BurningSkeleton(enemyConfig);
                case "MushroomGuy" ->     enemy = new MushroomGuy(enemyConfig);
                case "ShopKeeper" ->      enemy = new ShopKeeper(enemyConfig);
                case "ShulkerEnemy" ->    enemy = new ShulkerEnemy(enemyConfig);
                case "SlimeEnemy" ->      enemy = new SlimeEnemy(enemyConfig);
                case "BeeEnemy" ->        enemy = new BeeEnemy(enemyConfig);
                case "BeeQueen" ->        enemy = new BeeQueen(enemyConfig);
                case "CustomEffectCloud" -> enemy = new CustomEffectCloud(enemyConfig);
                case "HoneyPatch" ->      enemy = new HoneyPatch(enemyConfig);
                case "BatEnemy" ->        enemy = new BatEnemy(enemyConfig);
                case "WitchEnemy" ->      enemy = new WitchEnemy(enemyConfig);
                default -> {
                    DebugUtil.warning("Enemy.load: enemy-class '" +
                            enemyConfig.getString("enemy-class", "Enemy") + "' in '" + id + "' doesn't " +
                            "exist or is not defined."
                    );
                    enemy = new MobEnemy(enemyConfig);
                }
            }

            enemies.put(id, enemy);
        }
    }

    public static void knockback(@NotNull Entity attacker, @NotNull Entity victim) {
        double knockback = .3;
        Enemy enemy = Enemy.getEnemy(victim);
        if (enemy != null) {
            knockback = enemy.getKnockback();
        }
        knockback(attacker, victim, knockback);
    }

    public static void knockback(Entity attacker, Entity victim, double multiplier) {
        Location attackerLoc = attacker.getLocation();
        //attackerLoc.setPitch(attackerLoc.getPitch() + 15);

        Vector knockback = attackerLoc.toVector().subtract(victim.getLocation().toVector());
        victim.setVelocity(knockback.normalize().multiply(-1 * multiplier));
    }

    public static boolean isMean(Entity entity) {
        if (entity == null)
            return false;
        DataManager dataManager = new DataManager(entity);
        return dataManager.containsBoolean("is-mean") &&
                dataManager.getBoolean("is-mean");
    }

    public static boolean isEnemy(Entity entity) {
        if (entity == null)
            return false;
        DataManager dataManager = new DataManager(entity);
        return dataManager.containsString("type") &&
                dataManager.getString("type").equals("enemy");
    }

    public static DataManager getData(Entity entity) {
        return new DataManager(entity);
    }

    public Entity spawn(Location loc) {
        return spawn(loc, null, false, null);
    }

    public Entity spawn(Location loc, boolean isBoss) {
        return spawn(loc, null, isBoss, null);
    }

    public Entity spawn(Location loc, IGame game) {
        return spawn(loc, game, false, null);
    }

    public Entity spawn(Location loc, IGame game, boolean isImportant) {
        return spawn(loc, game, false, null, isImportant);
    }

    public Entity spawn(Location loc, LivingEntity summoner) {
        return spawn(loc, null, false, summoner);
    }

    public Entity spawn(Location loc, IGame game, LivingEntity summoner) {
        return spawn(loc, game, false, summoner);
    }

    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner) {
        return spawn(loc, game, isBoss, summoner, false);
    }

    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        if (loc.getWorld() == null)
            return null;

        // Call the event
        GameEntitySpawnEvent event = new GameEntitySpawnEvent(this);
        Bukkit.getPluginManager().callEvent(event);

        Entity spawnedEntity = loc.getWorld().spawnEntity(loc, entityType, false);
        return assignProperties(spawnedEntity, game, isBoss, summoner, isImportant);
    }

    protected Entity assignProperties(Entity entity, @Nullable IGame game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) {
        DataManager dataManager = new DataManager(entity);
        IGameDifficulty difficulty = game == null ? null : game.getStructure().getDifficulty();
        dataManager.setString("type", "enemy");
        dataManager.setString("id", id);
        dataManager.setDouble("life", life + (game == null ? 0 : (life * difficulty.getHealthMultiplier() * game.getCurrentLevel())));
        dataManager.setDouble("max-life", life + (game == null ? 0 : (life * difficulty.getHealthMultiplier() * game.getCurrentLevel())));
        dataManager.setBoolean("is-mean", isMean);
        dataManager.setBoolean("is-boss", isBoss);
        dataManager.setBoolean("is-frozen", false);
        dataManager.setBoolean("is-petrolled", false);
        dataManager.setBoolean("show-hp", this.showHP);

        dataManager.setBoolean("is-shooter", false);
        dataManager.setInt("gun-cooldown", 0);

        dataManager.setBoolean("is-alive", true);
        if (game != null) {
            dataManager.setString("game", game.getHost().getName());
            game.getEntities().add(entity);
        } else {
            dataManager.setString("game", "[null]");
        }

        // Baby / adult
        if (entity instanceof Ageable ageable) {
            if (this.isBaby)
                ageable.setBaby();
            else
                ageable.setAdult();
        }

        // Slime / magma cube size
        if ( entity instanceof Slime slime) {
            slime.setSize(this.size);
        }
        if ( entity instanceof MagmaCube magmaCube) {
            magmaCube.setSize(this.size);
        }

        // Invulnerability
        entity.setInvulnerable(this.isInvulnerable);

        // Use an armor stand to show invisible mobs' HP
        if (this.isInvisible && entity instanceof LivingEntity livingEntity) {
            livingEntity.setInvisible(true);
            DisplayText.spawnFollowingText(livingEntity, new Vector3d(0, livingEntity.getHeight(), 0), " ", armorStand ->
                    armorStand.setCustomName(livingEntity.getCustomName()));
        }

        // Silent entities
        if (this.isSilent) {
            entity.setSilent(true);
        }

        // Disable nether mob zombification
        if (entity instanceof PiglinAbstract piglin) {
            piglin.setImmuneToZombification(true);
        }
        if (entity instanceof Hoglin hoglin) {
            hoglin.setImmuneToZombification(true);
        }
        if (entity instanceof Strider strider) {
            strider.setShivering(false);
        }
        if (entity instanceof Steerable steerable) {
            steerable.setSaddle(this.hasSaddle);
        }

        // Important enemies count towards the enemy count
        dataManager.setBoolean("is-important", isImportant);
        if (game != null && isImportant) {
            game.addLevelSpawnedMobs(1);
            game.addRemainingMobs(1);
        }


        if (particle != null) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    entity.getWorld().spawnParticle(particle, entity.getLocation().add(0, entity.getHeight() / 2, 0), 7, 0.25, entity.getHeight() / 2, 0.25, 0);
                    if (entity.isDead()) {
                        this.cancel();
                    }
                }
            }.runTaskTimer(Shotcave.instance, 0, 5);
        }
        ////////////////////////////////////////////////
        // From this point on, only properties of Mob //
        ////////////////////////////////////////////////
        if (!(entity instanceof Mob mob)) {
            return entity;
        }

        // Custom name
        this.updateName(entity);

        // Attack damage
        AttributeInstance attribute = mob.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE);
        if (attribute != null)
            attribute.setBaseValue(damage + (difficulty == null ? 0 : (damage * difficulty.getDamageMultiplier() * game.getCurrentLevel())));

        // Speed
        this.setBaseSpeed(game, mob);

        // Range
        attribute = mob.getAttribute(Attribute.GENERIC_FOLLOW_RANGE);
        if (attribute != null)
            attribute.setBaseValue(range);

        mob.setNoDamageTicks(0);
        mob.setMaximumNoDamageTicks(0);
        mob.setNoActionTicks(0);
        mob.setRemoveWhenFarAway(false);

        // Passengers
        if (this.passengerId != null) {
            Enemy passengerEnemy = Enemy.getEnemy(this.passengerId);
            if (passengerEnemy != null) {
                Entity passenger = passengerEnemy.spawn(entity.getLocation(), game, isBoss, summoner, isImportant);
                entity.addPassenger(passenger);

            } else {
                DebugUtil.warning("Enemy.spawn: passenger for enemy '" + this.name + "' cannot be found ('" + this.passengerId + "')");
            }
        }

        // Summoned allies lifespan
        int lifeDuration = lifespan;
        if (summoner instanceof Player)
            lifeDuration = (int) (lifespan * (1 + Armor.getSummonLifeDuration(summoner) / 100));

        if (lifespan != -1) {
            final int[] mobLifeDurationLeft = {lifeDuration};
            DisplayText.spawnFollowingText(mob, new Vector3d(0, mob.getHeight() + .3, 0), " ", (as) -> {
                as.setCustomName(String.format("⌚ %.2f", (float) mobLifeDurationLeft[0] / 20));
                mobLifeDurationLeft[0]--;
                if (mobLifeDurationLeft[0] <= 0) {
                    as.remove();
                    kill(mob);
                }

                if (mob instanceof Wolf wolf && wolf.isSitting()) {
                    wolf.setSitting(false);
                }

                if (!isMean && (mob.getTarget() == null || mob.getTarget().isDead())) {

                    Entity closestEnemy = null;
                    double distMin = 100;

                    for (Entity nearbyEntity : mob.getNearbyEntities(10, 2, 10)) {
                        double newdist = nearbyEntity.getLocation().distance(mob.getLocation());
                        if (newdist <= distMin && nearbyEntity instanceof LivingEntity && nearbyEntity != mob && isMean(nearbyEntity) && !(nearbyEntity instanceof Player)) {
                            distMin = newdist;
                            closestEnemy = nearbyEntity;
                        }
                        mob.setTarget((LivingEntity) closestEnemy);
                    }
                }
            });
        }

        // Equipment
        this.setMobEquipment(dataManager, mob);

        return mob;
    }

    private void setMobEquipment(DataManager dataManager, Mob mob) {
        if (mob.getEquipment() == null)
            return;

        mob.getEquipment().clear();
        if (section.contains("equipment.helmet"))
            mob.getEquipment().setHelmet(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("equipment.helmet"))
            );
        if (section.contains("equipment.chestplate"))
            mob.getEquipment().setChestplate(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("equipment.chestplate"))
            );
        if (section.contains("equipment.leggings"))
            mob.getEquipment().setLeggings(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("equipment.leggings"))
            );
        if (section.contains("equipment.boots"))
            mob.getEquipment().setBoots(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("equipment.boots"))
            );
        if (section.contains("equipment.main")) {
            ItemStack handItem = LootTableManager.getItemFromLootEntry(section.getConfigurationSection("equipment.main"));
            mob.getEquipment().setItemInMainHand(handItem);

            Weapon weapon = Weapon.getWeapon(handItem);
            if (weapon instanceof Gun) {
                dataManager.setBoolean("is-shooter", true);
                dataManager.setInt("gun-cooldown", 0);
            }
        }
        if (section.contains("equipment.offhand"))
            mob.getEquipment().setItemInOffHand(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("equipment.offhand"))
            );
    }

    public void setBaseSpeed(@Nullable IGame game, Mob mob) {
        this.setSpeed(game, mob, this.speed);
    }

    public void setSpeed(IGame game, Mob mob, double speed) {
        IGameDifficulty difficulty = game == null ? null : game.getStructure().getDifficulty();

        AttributeInstance attribute;
        attribute = mob.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED);
        if (attribute != null)
            attribute.setBaseValue((speed * 0.2) + (difficulty == null ? 0 : (speed * 0.2 * difficulty.getSpeedMultiplier() * game.getCurrentLevel())));
        else
            DebugUtil.warning("Enemy.setBaseSpeed: no movement speed attribute is present");
    }

    public boolean kill(Entity entity) {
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

    private void spawnDeathMobs(Location loc, boolean isImportant, IGame game) {
        if (!doDeathSpawn()) return;
        int spawnAmount = GameMath.randint(getMinEnemyDeathSpawn(), getMaxEnemyDeathSpawn());
        for (int i = 0; i < spawnAmount; i++) {
            this.enemyDeathSpawn.spawn(loc.clone().add(GameMath.randomDouble() * 0.1, 0, GameMath.randomDouble() * 0.1), game, false, null, isImportant);
        }
    }

    public void damage(@NotNull Entity victim, @Nullable Entity attacker, double amount, DamageReason reason) {
        if (!(victim instanceof Damageable damageable)) return;
        damage(damageable, attacker, amount, reason, null);
    }

    public void damage(@NotNull Entity victim, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation) {
        if (!Enemy.isDamageInteractionLegal(attacker, victim, damageLocation)) {
            return;
        }

        Damageable damageable = (Damageable) victim;
        ExtraDamageInfo damageInfo = this.computeExtraDamage(victim, attacker, amount, reason, damageLocation);
        amount = damageInfo.amount();

        damageable.damage(amount);
        damageable.setLastDamageCause(new EntityDamageEvent(damageable, EntityDamageEvent.DamageCause.CUSTOM, amount));
        damage(damageable, attacker, amount, reason, damageLocation, damageInfo.isBonusDamage());
    }

    public void damage(@NotNull Damageable victim, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage) {
        Location loc = victim.getLocation();

        DataManager entDataManager = new DataManager(victim);
        if (!entDataManager.containsDouble("life")) {
            DebugUtil.warning("Enemy.onHurt: attempt to call onHurt of entity with no 'life' data");
            return;
        }

        IGamePlayer gamePlayer = null;
        IEnemy enemy = null;
        if (attacker instanceof Player player) {
            gamePlayer = GameManager.getGamePlayer(player);

            if (gamePlayer != null) {
                // Call game player damage entity event
                GamePlayerDamageGameEntityEvent event = new GamePlayerDamageGameEntityEvent(gamePlayer, reason, this, amount);
                Bukkit.getPluginManager().callEvent(event);
                if (event.isCancelled()) return;
            }
        } else {
            enemy = Enemy.getEnemy(attacker);

            // Call entity damage entity event
            GameLivingEntityDamageLivingEntityEvent event = new GameLivingEntityDamageLivingEntityEvent(this, enemy, amount);
            Bukkit.getPluginManager().callEvent(event);
            if (event.isCancelled()) return;
        }

        // Call the game entity damaged event
        GameLivingEntityDamagedEvent event = new GameLivingEntityDamagedEvent(this, gamePlayer, enemy, reason, amount);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        if (attacker != null)
            Enemy.knockback(attacker, victim);

        // Subtract life
        double life = entDataManager.getDouble("life");
        entDataManager.sub("life", amount);
        entDataManager.setDouble("life", Math.max(0.0, entDataManager.getDouble("life")));

        String floatingTextPrefix = "§c";
        if (isBonusDamage) {
            Location ptcLoc = damageLocation == null ? victim.getLocation().clone().add(0, victim.getHeight(), 0) : damageLocation;
            victim.getWorld().spawnParticle(Particle.CRIT, ptcLoc, 12, 0, 0, 0, 0.4);
            floatingTextPrefix = "§l§6";
        }

        // Summon invisible Armor Stand with damage quantity
        DisplayText.spawnFloatingText(loc, floatingTextPrefix + Math.round(amount), 1.0, 10);

        // Kill
        this.updateName(victim);
        if (life - amount <= 0) {
            this.kill(victim);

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
        if (victim.getFireTicks() > 0 && entDataManager.getBoolean("is-petrolled")) {
            entDataManager.setBoolean("is-petrolled", false);
            victim.setVelocity(victim.getVelocity().clone().add(new Vector(GameMath.randomDouble() * 2, 2, GameMath.randomDouble() * 2)));
            Explosion.spawn(victim.getLocation(), 5, 20, true);
        }

        // Sounds
        if (attacker instanceof Player player && (reason == DamageReason.RAYCAST || reason == DamageReason.PROJECTILE)) {
            float hitSoundPitch = 1.0f;
            if (isBonusDamage) hitSoundPitch = 1.4f;
            player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, hitSoundPitch);
        }
    }

    public ExtraDamageInfo computeExtraDamage(@NotNull Entity victim, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation) {
        boolean isBonusDamage = false;
        if (!this.requiresHeadshot && this.checkHeadshot(victim, damageLocation)) {
            amount *= HEADSHOT_MULTIPLIER;
            isBonusDamage = true;
        }

        if (reason == DamageReason.FROST && this.isFireType) {
            amount *= FIRE_TYPE_FROST_DAMAGE_MULTIPLIER;
            isBonusDamage = true;
        }

        // TODO: deal more ice damage to fire type enemies
        return new ExtraDamageInfo(amount, isBonusDamage);
    }

    public static boolean isDamageInteractionLegal(@Nullable Entity attacker, @NotNull Entity victim) {
        return isDamageInteractionLegal(attacker, victim, null);
    }

    public static boolean isDamageInteractionLegal(@Nullable Entity attacker, @NotNull Entity victim, @Nullable Location hitLocation) {
        if (attacker == null) {
            return true;
        }

        if (!(victim instanceof Damageable || victim instanceof Projectile))
            return false;
        Enemy victimEnemy = Enemy.getEnemy(victim);
        DataManager victimData = new DataManager(victim);
        if (victimEnemy != null) {
            if (!victimData.containsBoolean("is-alive")) {
                return false;
            }
            if (!victimData.getBoolean("is-alive")) {
                return false;
            }
        }
        if (attacker instanceof Player player && Weapon.getWeapon(player) == null) {
            return false;
        }
        if (hitLocation != null) {
            if (victimEnemy != null && victimEnemy.requiresHeadshot && !victimEnemy.checkHeadshot(victim, hitLocation)) {
                return false;
            }
        }

        return isAlly(attacker) != isAlly(victim);
    }

    private static boolean isAlly(Entity entity) {
        return (entity instanceof Player || !isMean(entity));
    }

    public void updateName(Entity entity) {
        DataManager dataManager = new DataManager(entity);
        if (!dataManager.containsDouble("life"))
            return;

        boolean showHP = dataManager.getBoolean("show-hp");
        entity.setCustomNameVisible(showHP);
        if (!showHP) {
            return;
        }

        double life = dataManager.getDouble("life");
        int lifeInt = (int) Math.ceil(life);
        entity.setCustomName(Text.format("ui.health-bar",
                (isMean ? "§r" : "§a") + lifeInt,
                UIManager.getBar(
                        (int) Math.round(life), (int) this.life,
                        GameMath.clamp((int) (this.life / 4), 5, 50),
                        (life <= this.life * 0.2) ? "§c" : (isMean ? "§r" : "§a")
                )
        ));
    }

    public void applyIceEffect(Entity victim, Weapon weapon) {
        if (!(victim instanceof LivingEntity entity))
            return;

        long startTime = System.currentTimeMillis();
        int iceLenTicks = weapon.getIceLen();
        long iceLenMillis = (long) weapon.getIceLen() * 50; // 50 == 1000 / 20

        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, iceLenTicks, 3, true, false));

        DataManager victimData = new DataManager(victim);
        if (victimData.getBoolean("is-frozen")) {
            return;
        }
        victimData.setBoolean("is-frozen", true);

        ArmorStand armorStand = DisplayText.spawnFollowingText(
                victim,
                new Vector3d(0, victim.getHeight() - 1.9, 0),
                "",
                (stand) -> {
                    stand.setGravity(false);
                    Objects.requireNonNull(stand.getEquipment()).setHelmet(new ItemStack(Material.ICE));
                    stand.setRotation(entity.getLocation().getYaw(), entity.getLocation().getPitch());
                }
        );
        assert armorStand != null;

        Enemy enemy = this;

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
                    victimData.setBoolean("is-frozen", false);
                    armorStand.remove();
                    entity.removePotionEffect(PotionEffectType.SLOW);
                    return;
                }

                enemy.damage(entity, null, 1, DamageReason.FROST);
                entity.getWorld().spawnParticle(Particle.SNOWFLAKE, entity.getLocation().clone().add(0, entity.getHeight() / 2, 0), 7, 0.25, entity.getHeight() / 2, 0.25, 0);
            }
        }.runTaskTimer(Shotcave.instance, 0, 10);
    }

    // TODO: generic class for effects
    public void applyPetrolEffect(Entity victim, Weapon weapon) {
        if (!(victim instanceof LivingEntity entity))
            return;

        long startTime = System.currentTimeMillis();
        int iceLenTicks = weapon.getPetrolLen();
        long iceLenMillis = (long) weapon.getPetrolLen() * 50; // 50 == 1000 / 20

        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, iceLenTicks, 1, true, false));

        DataManager victimData = new DataManager(victim);
        if (victimData.getBoolean("is-petrolled")) {
            return;
        }
        victimData.setBoolean("is-petrolled", true);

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
                if (timeRun >= iceLenMillis || !victimData.getBoolean("is-petrolled")) {
                    this.cancel();
                    victimData.setBoolean("is-petrolled", false);
                    entity.removePotionEffect(PotionEffectType.SLOW);
                    return;
                }

                //enemy.damage(entity, null, 1, DamageReason.FROST);
                entity.getWorld().spawnParticle(Particle.SQUID_INK, entity.getLocation().add(0, entity.getHeight() / 2, 0), 7, 0.25, entity.getHeight() / 2, 0.25, 0);
            }
        }.runTaskTimer(Shotcave.instance, 0, 5);
    }


    public boolean checkHeadshot(Entity victim, Location hitLocation) {
        if (!this.isHeadshottable || hitLocation == null)
            return false;
        if (victim instanceof LivingEntity livingVictim) {
            double y = livingVictim.getEyeLocation().getY();
            return (hitLocation.getY() - 0.25 <= y && y <= hitLocation.getY() + 0.25);
        }
        return false;
    }
    public ConfigurationSection getSection() {
        return section;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public double getSpeed() {
        return speed;
    }

    public int getDamage() {
        return damage;
    }

    public int getLifespan() {
        return lifespan;
    }

    public double getMaxHealth() {
        return life;
    }

    public double getKnockback() {
        return knockback;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public LootTableManager getLootTableManager() {
        return lootTableManager;
    }

    public Enemy getEnemyDeathSpawn() {
        return enemyDeathSpawn;
    }

    public int getMinEnemyDeathSpawn() {
        return minEnemyDeathSpawn;
    }

    public int getMaxEnemyDeathSpawn() {
        return maxEnemyDeathSpawn;
    }

    public boolean doDeathSpawn() {
        return doDeathSpawn;
    }

    public double getRange() {
        return range;
    }

    public boolean isMean() {
        return isMean;
    }

    public double getHeadSize() {
        return headSize;
    }

    public Particle getParticle() {
        return particle;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public boolean isBaby() {
        return isBaby;
    }

    public boolean isHeadshottable() {
        return isHeadshottable;
    }

    public boolean isInvisible() {
        return isInvisible;
    }

    public boolean requiresHeadshot() {
        return requiresHeadshot;
    }

    public boolean isShowHP() {
        return showHP;
    }

    public boolean isInvulnerable() {
        return isInvulnerable;
    }

    public boolean isFireType() {
        return isFireType;
    }

    public boolean isSilent() {
        return isSilent;
    }

    public int getSize() {
        return size;
    }

    @Override
    public IGame getGame() {
        throw new NotImplementedException("Enemy.getGame: not implemented refacto WIP");
    }
}
