package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GameStructure;
import fr.theobosse.roguelike.loot.LootTableManager;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.DamageReason;
import fr.theobosse.roguelike.objects.Explosion;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.*;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import fr.theobosse.roguelike.ui.UIManager;
import java.util.ArrayList;
import java.util.Objects;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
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

/**
 * "Abstract" class for an enemy. Does not store value for a specific entity,
 * but rather generic data about a type of enemy. For data specific to an
 * entity, use a DataManager.
 */
public class Enemy {

  public static ArrayList<Enemy> enemies = new ArrayList<>();
  public final int damage;
  private final double life;
  private final double speed;
  private final String name;
  private final int xp;
  private final String id;
  private final EntityType entityType;
  private final ConfigurationSection section;
  private final Boolean isMean;
  private final int lifespan;
  private final LootTableManager lootTableManager;
  private final double knockback;

  // Spawn entities after death
  private boolean doDeathSpawn;
  private Enemy enemyDeathSpawn;
  private int minEnemyDeathSpawn;
  private int maxEnemyDeathSpawn;
  private final double range;

  public Enemy(ConfigurationSection config) {
    this.section = config;

    this.id = config.getCurrentPath();
    this.life = config.getInt("hp", 10);
    this.damage = config.getInt("damage", 1);
    this.speed = config.getDouble("speed", 1.0);
    this.name = config.getString("name", "Enemy");
    this.xp = config.getInt("xp", 0);
    this.entityType =
        EntityType.valueOf(config.getString("entity-type", "PIG"));
    this.isMean = config.getBoolean("is-mean", true);
    this.lifespan = config.getInt("mob-life-duration", -1);
    this.knockback = config.getDouble("knockback", .4);
    this.range = config.getDouble("range", 30.0);

    if (config.contains("loot-id")) {
      ConfigurationSection lootConfig =
          LootTableManager.getLootTableConfigById(config.getString("loot-id"));
      assert lootConfig != null;
      this.lootTableManager = new LootTableManager(lootConfig);

    } else {
      //            DebugUtil.warning("Enemy.<init>: enemy '" + this.id + "'
      //            doesn't have loot-id property, defaulting " +
      //                    "to empty loot table. Please provide a loot table in
      //                    mobs.yml");
      this.lootTableManager = new LootTableManager();
    }

    this.doDeathSpawn = false;
    ConfigurationSection deathSpawnConfig =
        config.getConfigurationSection("death-spawn");
    if (config.contains("death-spawn") && deathSpawnConfig != null) {
      this.enemyDeathSpawn =
          Enemy.getEnemy(deathSpawnConfig.getString("enemy-id"));
      if (this.enemyDeathSpawn == null) {
        DebugUtil.warning("Enemy.<init>: no enemy with id '" +
                          deathSpawnConfig.getString("enemy-id") +
                          "' in death-spawn.enemy-id for enemy '" + this.id +
                          "'");
      }
      Vector2i amountRange = ConfigUtils.getRange(deathSpawnConfig, "amount");
      this.minEnemyDeathSpawn = amountRange.x;
      this.maxEnemyDeathSpawn = amountRange.y;
      this.doDeathSpawn = true;
    }
  }

  public static Enemy getEnemy(String id) {
    // TODO: use a hash map instead, for now this is good enough
    for (Enemy e : enemies)
      if (e.id.equals(id))
        return e;
    return null;
  }

  public static Enemy getEnemy(Entity entity) {
    if (entity == null)
      return null;
    DataManager dataManager = new DataManager(entity);
    if (!(dataManager.containsString("type") &&
          dataManager.getString("type").equals("enemy"))) {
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
      ConfigurationSection enemyConfig =
          Objects.requireNonNull(config.getConfigurationSection(id));
      switch (enemyConfig.getString("enemy-class", "Enemy")) {
                case "Enemy" -> enemies.add(new Enemy(enemyConfig));
                case "BabySpider" -> enemies.add(new BabySpider(enemyConfig));
                case "MotherSpider" -> enemies.add(new MotherSpider(enemyConfig));
                case "DynamiteEntity" -> enemies.add(new DynamiteEntity(enemyConfig));
                case "TNTZombie" -> enemies.add(new TNTZombie(enemyConfig));
                default -> {
                    DebugUtil.warning("Enemy.load: enemy-class '" +
                            enemyConfig.getString("enemy-class", "Enemy") + "' in '" + id + "' doesn't " +
                            "exist or is not defined.");
                    enemies.add(new Enemy(enemyConfig));
                }
            }
        }
    }

    public static void knockback(@NotNull Entity attacker, @NotNull Entity attacked) {
        double knockback = .4;
        Enemy enemy = Enemy.getEnemy(attacked);
        if (enemy != null) {
            knockback = enemy.getKnockback();
        }
        knockback(attacker, attacked, knockback);
    }

    public static void knockback(Entity attacker, Entity victim, double multiplier) {
        Location attackerLoc = attacker.getLocation();
        //attackerLoc.setPitch(attackerLoc.getPitch() + 15);

        Vector knockback = attackerLoc.toVector().subtract(victim.getLocation().toVector());
        victim.setVelocity(knockback.normalize().multiply(-1 * multiplier));
    }

    public static boolean isEnemy(Entity entity) {
        if (entity == null)
            return false;
        DataManager dataManager = new DataManager(entity);
        return dataManager.containsBoolean("is-mean") &&
                dataManager.getBoolean("is-mean");
    }

    public static boolean isEnemyTypeClassToPleaseGaspard(Entity entity) {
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

    public Entity spawn(Location loc, Game game) {
        return spawn(loc, game, false, null);
    }

    public Entity spawn(Location loc, LivingEntity summoner) {
        return spawn(loc, null, false, summoner);
    }

    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner) {
        if (loc.getWorld() == null)
            return null;

        Entity spawnedEntity = loc.getWorld().spawnEntity(loc, entityType);
        return assignProperties(spawnedEntity, game, isBoss, summoner);
    }

    public Entity assignProperties(Entity entity, @Nullable Game game, boolean isBoss, @Nullable LivingEntity summoner) {
        DataManager dataManager = new DataManager(entity);
        GameStructure.GameDifficulty difficulty = game == null ? null :
                  game.getStructure().getDifficulty();
                  dataManager.setString("type", "enemy");
                  dataManager.setString("id", id);
                  dataManager.setDouble(
                      "life",
                      life + (game == null
                                  ? 0
                                  : (life * difficulty.getHealthMultiplier() *
                                     game.getCurrentLevel())));
                  dataManager.setDouble(
                      "max-life",
                      life + (game == null
                                  ? 0
                                  : (life * difficulty.getHealthMultiplier() *
                                     game.getCurrentLevel())));
                  dataManager.setBoolean("is-mean", isMean);
                  dataManager.setBoolean("is-boss", isBoss);
                  dataManager.setBoolean("is-frozen", false);
                  dataManager.setBoolean("is-petrolled", false);
                  dataManager.setBoolean("is-explosive", false);

                  dataManager.setBoolean("is-alive", true);
                  if (game != null)
                    dataManager.setString("game", game.getHost().getName());

                  ////////////////////////////////////////////////
                  // From this point on, only properties of Mob //
                  ////////////////////////////////////////////////
                  if (!(entity instanceof Mob mob)) {
                    return entity;
                  }

                  AttributeInstance attribute =
                      mob.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE);
                  if (attribute != null)
                    attribute.setBaseValue(
                        damage +
                        (difficulty == null
                             ? 0
                             : (damage * difficulty.getDamageMultiplier() *
                                game.getCurrentLevel())));

                  attribute =
                      mob.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED);
                  if (attribute != null)
                    attribute.setBaseValue(
                        (speed * 0.2) +
                        (difficulty == null
                             ? 0
                             : (speed * 0.2 * difficulty.getSpeedMultiplier() *
                                game.getCurrentLevel())));

                  attribute = mob.getAttribute(Attribute.GENERIC_FOLLOW_RANGE);
                  if (attribute != null)
                    attribute.setBaseValue(range);

                  mob.setNoDamageTicks(0);
                  mob.setMaximumNoDamageTicks(0);
                  mob.setNoActionTicks(0);
                  mob.setRemoveWhenFarAway(false);

                  int lifeDuration = lifespan;

                  if (summoner != null)
                    lifeDuration =
                        (int)(lifespan *
                              (1 +
                               Armor.getSummonLifeDuration(summoner) / 100));

                  if (!isMean && lifespan != -1) {
                    final int[] mobLifeDurationLeft = {lifeDuration};
                    DisplayText.spawnFollowingText(
                        mob, new Vector3d(0, mob.getHeight() + .3, 0),
                        "§cREMAINING TIME", (as) -> {
                          as.setCustomName(String.format(
                              "⌚ %.2f", (float)mobLifeDurationLeft[0] / 20));
                          mobLifeDurationLeft[0]--;
                          if (mobLifeDurationLeft[0] <= 0) {
                            as.remove();
                            die(mob);
                          }

                          if (mob.getType().equals(EntityType.WOLF) &&
                              ((Wolf)mob).isSitting()) {
                            ((Wolf)mob).setSitting(false);
                          }

                          if (mob.getTarget() == null ||
                              mob.getTarget().isDead()) {

                            Entity closestEnemy = null;
                            double distMin = 100;

                            for (Entity nearbyEntity :
                                 mob.getNearbyEntities(10, 2, 10)) {
                              double newdist =
                                  nearbyEntity.getLocation().distance(
                                      mob.getLocation());
                              if (newdist <= distMin &&
                                  nearbyEntity instanceof LivingEntity &&
                                  nearbyEntity != mob &&
                                  isEnemy(nearbyEntity) &&
                                  !(nearbyEntity instanceof Player)) {
                                distMin = newdist;
                                closestEnemy = nearbyEntity;
                              }
                              mob.setTarget((LivingEntity)closestEnemy);
                            }
                          }
                        });
                  }

                  if (mob.getEquipment() == null)
                    return mob;
                  if (section.contains("equipment.helmet"))
                    mob.getEquipment().setHelmet(
                        LootTableManager.getItemFromLootEntry(
                            section.getConfigurationSection(
                                "equipment.helmet")));
                  if (section.contains("equipment.chestplate"))
                    mob.getEquipment().setChestplate(
                        LootTableManager.getItemFromLootEntry(
                            section.getConfigurationSection(
                                "equipment.chestplate")));
                  if (section.contains("equipment.leggings"))
                    mob.getEquipment().setLeggings(
                        LootTableManager.getItemFromLootEntry(
                            section.getConfigurationSection(
                                "equipment.leggings")));
                  if (section.contains("equipment.boots"))
                    mob.getEquipment().setBoots(
                        LootTableManager.getItemFromLootEntry(
                            section.getConfigurationSection(
                                "equipment.boots")));
                  if (section.contains("equipment.main"))
                    mob.getEquipment().setItemInMainHand(
                        LootTableManager.getItemFromLootEntry(
                            section.getConfigurationSection("equipment.main")));
                  if (section.contains("equipment.offhand"))
                    mob.getEquipment().setItemInOffHand(
                        LootTableManager.getItemFromLootEntry(
                            section.getConfigurationSection(
                                "equipment.offhand")));

                  // Custom name
                  updateName(entity);
                  entity.setCustomNameVisible(true);

                  return mob;
                }

                public boolean die(Entity entity) {
                  if (entity.isDead())
                    return false;

                  DataManager data = new DataManager(entity);
                  if (!data.containsBoolean("is-alive"))
                    return false;

                  if (!data.getBoolean("is-alive"))
                    return false;

                  if (entity instanceof Tameable tameable) {
                    tameable.setOwner(null);
                  }

                  if (entity instanceof Damageable) {
                    ((Damageable)entity).setHealth(0.0);
                  } else {
                    entity.remove();
                  }

                  data.setBoolean("is-alive", false);

                  Enemy enemy = data.getEnemy();
                  ConfigurationSection section =
                      Objects.requireNonNull(Configs.getConfig("mobs"))
                          .getConfigurationSection(enemy.getId());
                  Location loc = entity.getLocation();
                  if (section == null) {
                    DebugUtil.warning(
                        "Enemy.die: attempt to kill enemy with no config section");
                    return false;
                  }

                  //((ExperienceOrb) entity.getWorld().spawn(loc,
                  // Objects.requireNonNull(EntityType.EXPERIENCE_ORB.getEntityClass()))).setExperience(section.getInt("xp"));
                  enemy.getLootTableManager().dropRandomItems(
                      entity.getLocation());

                  if (enemy.isDoDeathSpawn()) {
                    int spawnAmount =
                        GameMath.randint(enemy.getMinEnemyDeathSpawn(),
                                         enemy.getMaxEnemyDeathSpawn());
                    for (int i = 0; i < spawnAmount; i++) {
                      enemy.getEnemyDeathSpawn().spawn(
                          loc.clone().add(GameMath.randomDouble() * 0.1, 0,
                                          GameMath.randomDouble() * 0.1));
                    }
                  }

                  if (data.containsString("game")) {
                    Game game = GameManager.getGame(data.getString("game"));
                    if (data.containsBoolean("is-boss") &&
                        data.getBoolean("is-boss")) {
                      if (game != null)
                        game.setBoss(null);
                    }
                    if (game != null)
                      game.getMobs().remove(entity);
                  }

                  return true;
                }

                public void damage(@NotNull Entity hitEntity,
                                   @Nullable Entity damager, double amount,
                                   DamageReason reason) {
                  if (!(hitEntity instanceof Damageable damageable))
                    return;
                  DataManager dataManager = new DataManager(hitEntity);
                  if (!dataManager.containsBoolean("is-alive"))
                    return;
                  if (!dataManager.getBoolean("is-alive"))
                    return;

                  if (damager instanceof Player player) {
                    Weapon weapon = Weapon.getWeapon(player);
                    if (weapon == null)
                      return;
                  }

                  damageable.damage(amount);
                  damageable.setLastDamageCause(new EntityDamageEvent(
                      damageable, EntityDamageEvent.DamageCause.CUSTOM,
                      amount));
                  //        if (damager != null)
                  //            Enemy.knockback(damager, hitEntity);
                  onDamage(damageable, damager, amount, reason);
                }

                public void onDamage(@NotNull Damageable hitEntity,
                                     @Nullable Entity damager, double amount,
                                     DamageReason reason) {
                  DataManager dataManager = new DataManager(hitEntity);

                  Location loc = hitEntity.getLocation();

                  DataManager entDataManager = new DataManager(hitEntity);
                  if (!entDataManager.containsDouble("life")) {
                    DebugUtil.warning(
                        "Enemy.onHurt: attempt to call onHurt of entity with no 'life' data");
                    return;
                  }

                  // Subtract life
                  double life = entDataManager.getDouble("life");
                  entDataManager.sub("life", amount);
                  entDataManager.setDouble(
                      "life", Math.max(0.0, entDataManager.getDouble("life")));

                  // Summon invisible Armor Stand with damage quantity
                  DisplayText.spawnFloatingText(loc, "§c" + Math.round(amount),
                                                1.0, 10);

                  // Kill
                  this.updateName(hitEntity);
                  if (life - amount <= 0) {
                    this.die(hitEntity);
                  }

                  // Effect interactions
                  if (hitEntity.getFireTicks() > 0 &&
                      entDataManager.getBoolean("is-petrolled")) {
                    entDataManager.setBoolean("is-petrolled", false);
                    hitEntity.setVelocity(hitEntity.getVelocity().clone().add(
                        new Vector(GameMath.randomDouble() * 2, 2,
                                   GameMath.randomDouble() * 2)));
                    Explosion.spawn(hitEntity.getLocation(), 5, 20, true);
                  }
                }

                public void updateName(Entity entity) {
                  DataManager dataManager = new DataManager(entity);
                  if (!dataManager.containsDouble("life"))
                    return;

                  double life = dataManager.getDouble("life");
                  int lifeInt = (int)Math.ceil(life);
                  entity.setCustomName(Text.format(
                      "ui.health-bar", (isMean ? "§r" : "§a") + lifeInt,
                      UIManager.getBar(
                          (int)Math.round(life), (int)this.life,
                          GameMath.clamp((int)(this.life / 4), 5, 50),
                          (life <= this.life * 0.2) ? "§c"
                                                    : (isMean ? "§r" : "§a"))));
                }

                public void applyIceEffect(Entity victim, Weapon weapon) {
                  if (!(victim instanceof LivingEntity entity))
                    return;

                  long startTime = System.currentTimeMillis();
                  int iceLenTicks = weapon.getIceLen();
                  long iceLenMillis =
                      (long)weapon.getIceLen() * 50; // 50 == 1000 / 20

                  entity.addPotionEffect(new PotionEffect(
                      PotionEffectType.SLOW, iceLenTicks, 3, true, false));

                  DataManager victimData = new DataManager(victim);
                  if (victimData.getBoolean("is-frozen")) {
                    return;
                  }
                  victimData.setBoolean("is-frozen", true);

                  ArmorStand armorStand = DisplayText.spawnFollowingText(
                      victim, new Vector3d(0, victim.getHeight() - 1.9, 0), "",
                      (stand) -> {
                        stand.setGravity(false);
                        stand.getEquipment().setHelmet(
                            new ItemStack(Material.ICE));
                        stand.setRotation(entity.getLocation().getYaw(),
                                          entity.getLocation().getPitch());
                      });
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
                      entity.getWorld().spawnParticle(
                          Particle.SNOWFLAKE,
                          entity.getLocation().add(0, entity.getHeight() / 2,
                                                   0),
                          7, 0.25, entity.getHeight() / 2, 0.25, 0);
                    }
                  }.runTaskTimer(RogueLike.instance, 0, 10);
                }

                public void applyPetrolEffect(Entity victim, Weapon weapon) {
                  if (!(victim instanceof LivingEntity entity))
                    return;

                  long startTime = System.currentTimeMillis();
                  int iceLenTicks = weapon.getPetrolLen();
                  long iceLenMillis =
                      (long)weapon.getPetrolLen() * 50; // 50 == 1000 / 20

                  entity.addPotionEffect(new PotionEffect(
                      PotionEffectType.SLOW, iceLenTicks, 1, true, false));

                  DataManager victimData = new DataManager(victim);
                  if (victimData.getBoolean("is-petrolled")) {
                    return;
                  }
                  victimData.setBoolean("is-petrolled", true);

                  // Remove target
                  if (entity instanceof Mob mob && mob.getTarget() != null)
                    mob.setTarget(null);

                  Enemy enemy = this;
                  new BukkitRunnable() {
                    @Override
                    public void run() {
                      if (entity.isDead()) {
                        this.cancel();
                        return;
                      }
                      long timeRun = System.currentTimeMillis() - startTime;
                      if (timeRun >= iceLenMillis ||
                          !victimData.getBoolean("is-petrolled")) {
                        this.cancel();
                        victimData.setBoolean("is-petrolled", false);
                        entity.removePotionEffect(PotionEffectType.SLOW);
                        return;
                      }

                      // enemy.damage(entity, null, 1, DamageReason.FROST);
                      entity.getWorld().spawnParticle(
                          Particle.SQUID_INK,
                          entity.getLocation().add(0, entity.getHeight() / 2,
                                                   0),
                          7, 0.25, entity.getHeight() / 2, 0.25, 0);
                    }
                  }.runTaskTimer(RogueLike.instance, 0, 5);
                }

                public static boolean isDamageInteractionLegal(Entity attacker,
                                                               Entity victim) {
                  DataManager attackerData = new DataManager(attacker);
                  if (!(victim instanceof Damageable)) {
                    return false;
                  }
                  return !(isAlly(attacker) && isAlly(victim));
                }

                private static boolean isAlly(Entity entity) {
                  DataManager data = new DataManager(entity);
                  return (entity instanceof Player || !isEnemy(entity));
                }

                public ConfigurationSection getSection() { return section; }

                public String getName() { return name; }

                public String getId() { return id; }

                public double getSpeed() { return speed; }

                public int getDamage() { return damage; }

                public int getLifespan() { return lifespan; }

                public double getLife() { return life; }

                public int getXp() { return xp; }

                public double getKnockback() { return knockback; }

                public EntityType getEntityType() { return entityType; }

                public LootTableManager getLootTableManager() {
                  return lootTableManager;
                }

                public Enemy getEnemyDeathSpawn() { return enemyDeathSpawn; }

                public int getMinEnemyDeathSpawn() {
                  return minEnemyDeathSpawn;
                }

                public int getMaxEnemyDeathSpawn() {
                  return maxEnemyDeathSpawn;
                }

                public boolean isDoDeathSpawn() { return doDeathSpawn; }
    }
