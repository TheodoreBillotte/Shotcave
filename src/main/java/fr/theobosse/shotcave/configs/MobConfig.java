package fr.theobosse.shotcave.configs;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.api.entities.IMobConfig;
import fr.theobosse.shotcave.api.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.IGameDifficulty;
import fr.theobosse.shotcave.api.manager.*;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.loot.LootTableManager;
import fr.theobosse.shotcave.objects.Armor;
import fr.theobosse.shotcave.objects.entities.GameLivingEntity;
import fr.theobosse.shotcave.objects.weapons.Gun;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.tools.GameManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.ArrayList;

/**
 * class for an enemy. Does not store value for a specific entity, but rather generic data about a
 * type of enemy. For data specific to an entity, use a DataManager.
 */
public class MobConfig implements IMobConfig {
    public static final double HEADSHOT_MULTIPLIER = 1.5;
    public static final double FIRE_TYPE_FROST_DAMAGE_MULTIPLIER = 2;


    public final ArrayList<GameEntityModule> modules = new ArrayList<>();
    public final ArrayList<GameEntityUpdateModule> updateModules = new ArrayList<>();


    public final int damage;
    private final double life;
    private final boolean isInvulnerable;
    private final double speed;
    private final String name;
    private final String id;
    private final EntityType entityType;
    private final ConfigurationSection section;
    private final boolean isEnemy;
    private final boolean isBaby;
    private final boolean isInvisible;
    private final int lifespan;
    private final LootTableManager lootTableManager;
    private final double knockback;
    private final Particle particle;
    private final String passengerId;
    private final boolean showHP;
    private final double range;
    private final boolean isHeadshottable;
    private final boolean isSilent;
    private final boolean requiresHeadshot;
    private final double headSize;
    private final boolean isFireType;
    private final boolean hasSaddle;

    public MobConfig(ConfigurationSection config) {
        Particle particleValue;
        this.section = config;

        this.id = config.getCurrentPath();
        this.name = Text.get("enemy." + this.id);
        this.entityType = EntityType.valueOf(config.getString("entity-type", "PIG"));

        this.isEnemy = config.getBoolean("is-enemy", true);

        this.life = config.getInt("hp", -1);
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

        if (config.contains("loot-id")) {
            ConfigurationSection lootConfig = LootTableManager.getLootTableConfigById(config.getString("loot-id"));
            assert lootConfig != null;
            this.lootTableManager = new LootTableManager(lootConfig);
        } else {
            this.lootTableManager = new LootTableManager();
        }

        // Modules
        for (String module : GameEntityModuleManager.getModuleNames()) {
            if (config.contains(module)) {
                ConfigurationSection section = config.getConfigurationSection(module);
                GameEntityModule moduleInstance = GameEntityModuleManager.getModule(module, section != null ? section : config);
                this.modules.add(moduleInstance);

                if (moduleInstance instanceof GameEntityUpdateModule updateModule)
                    this.updateModules.add(updateModule);
            }
        }
    }

    public IGameEntity spawn(Location loc, IGame game) {
        return spawn(loc, game, false, null);
    }

    public IGameEntity spawn(Location loc, IGame game, boolean isImportant) {
        return spawn(loc, game, false, null, isImportant);
    }

    public IGameEntity spawn(Location loc, IGame game, LivingEntity summoner) {
        return spawn(loc, game, false, summoner);
    }

    public IGameEntity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner) {
        return spawn(loc, game, isBoss, summoner, false);
    }

    public IGameEntity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        if (loc.getWorld() == null)
            return null;

        Entity spawnedEntity = null;
        for (GameEntityModule module : this.modules) {
            spawnedEntity = module.getSpawnedEntity(entityType, loc);
            if (spawnedEntity != null)
                break;
        }

        if (spawnedEntity == null)
            spawnedEntity = loc.getWorld().spawnEntity(loc, entityType, false);

        try {
            IGameEntity propertiesAssigned = assignProperties(spawnedEntity, game, isBoss, summoner, isImportant);

            // Call the event
            GameEntitySpawnEvent event = new GameEntitySpawnEvent(propertiesAssigned);
            Bukkit.getPluginManager().callEvent(event);
            return propertiesAssigned;
        } catch (NotAGameEntityException e) {
            LoggerUtil.warning("Enemy.spawn: " + e.getMessage());
            return null;
        }
    }

    protected IGameEntity assignProperties(Entity entity, @Nullable IGame game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) throws NotAGameEntityException {
        DataContainer dataContainer = new DataContainer(entity);
        IGameDifficulty difficulty = game == null ? null : game.getStructure().getDifficulty();
        dataContainer.setString("type", "enemy");
        dataContainer.setString("id", id);
        dataContainer.setDouble("life", life + (game == null ? 0 : (life * difficulty.getHealthMultiplier() * game.getCurrentLevel())));
        dataContainer.setBoolean("is-enemy", isEnemy);
        dataContainer.setBoolean("is-boss", isBoss);
        dataContainer.setBoolean("is-frozen", false);
        dataContainer.setBoolean("is-petrolled", false);
        dataContainer.setBoolean("show-hp", this.showHP);

        dataContainer.setBoolean("is-shooter", false);
        dataContainer.setInt("gun-cooldown", 0);

        dataContainer.setBoolean("is-alive", true);
        if (game != null) {
            dataContainer.setString("game", game.getHost().getName());
            game.getEntities().add(entity);
        } else {
            dataContainer.setString("game", "[null]");
        }

        // Baby / adult
        if (entity instanceof Ageable ageable) {
            if (this.isBaby)
                ageable.setBaby();
            else
                ageable.setAdult();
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
        dataContainer.setBoolean("is-important", isImportant);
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
        IGameEntity gameEntity = EntityManager.getGameEntity(entity);
        if (gameEntity == null)
            throw new NotAGameEntityException("Entity '" + entity.getType() + "' is not a GameEntity");

        if (!(entity instanceof Mob mob) || !(gameEntity instanceof GameLivingEntity gameLivingEntity))
            return gameEntity;

        // Custom name
        gameLivingEntity.updateName();

        // Attack damage
        AttributeInstance attribute = mob.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE);
        if (attribute != null)
            attribute.setBaseValue(damage + (difficulty == null ? 0 : (damage * difficulty.getDamageMultiplier() * game.getCurrentLevel())));

        // Speed
        gameLivingEntity.setBaseSpeed();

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
            MobConfig passengerEnemy = MobConfigManager.getConfigEntity(this.passengerId);
            if (passengerEnemy != null) {
                IGameEntity passenger = passengerEnemy.spawn(entity.getLocation(), game, isBoss, summoner, isImportant);
                entity.addPassenger(passenger.getEntity());

            } else {
                LoggerUtil.warning("Enemy.spawn: passenger for enemy '" + this.name + "' cannot be found ('" + this.passengerId + "')");
            }
        }

        IGamePlayer gameSummoner;
        // Summoned allies lifespan
        int lifeDuration = lifespan;
        if (summoner instanceof Player player) {
            lifeDuration = (int) (lifespan * (1 + Armor.getSummonLifeDuration(summoner) / 100));
            gameSummoner = GameManager.getGamePlayer(player);
        } else {
            gameSummoner = null;
        }

        if (lifespan != -1) {
            final int[] mobLifeDurationLeft = {lifeDuration};
            DisplayText.spawnFollowingText(mob, new Vector3d(0, mob.getHeight() + .3, 0), " ", (as) -> {
                as.setCustomName(String.format("⌚ %.2f", (float) mobLifeDurationLeft[0] / 20));
                mobLifeDurationLeft[0]--;
                if (mobLifeDurationLeft[0] <= 0) {
                    as.remove();
                    gameLivingEntity.kill(gameSummoner, DamageReason.NATURAL);
                }

                if (mob instanceof Wolf wolf && wolf.isSitting()) {
                    wolf.setSitting(false);
                }

                if (!isEnemy && (mob.getTarget() == null || mob.getTarget().isDead())) {

                    Entity closestEnemy = null;
                    double distMin = 100;

                    for (Entity nearbyEntity : mob.getNearbyEntities(10, 2, 10)) {
                        double newdist = nearbyEntity.getLocation().distance(mob.getLocation());

                        if (newdist > distMin || !(nearbyEntity instanceof LivingEntity) || nearbyEntity == mob
                                || nearbyEntity.isDead() || nearbyEntity instanceof Player)
                            continue;

                        IGameLivingEntity nearbyEnemy = EntityManager.getGameLivingEntity(nearbyEntity);

                        if (nearbyEnemy != null && nearbyEnemy.isEnemy()) {
                            distMin = newdist;
                            closestEnemy = nearbyEntity;
                        }
                        mob.setTarget((LivingEntity) closestEnemy);
                    }
                }
            });
        }

        // Equipment
        this.setMobEquipment(dataContainer, mob);
        return gameEntity;
    }

    private void setMobEquipment(DataContainer dataContainer, Mob mob) {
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

            Weapon weapon = WeaponConfigManager.getWeapon(handItem);
            if (weapon instanceof Gun) {
                dataContainer.setBoolean("is-shooter", true);
                dataContainer.setInt("gun-cooldown", 0);
            }
        }
        if (section.contains("equipment.offhand"))
            mob.getEquipment().setItemInOffHand(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("equipment.offhand"))
            );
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

    public double getRange() {
        return range;
    }

    public boolean isEnemy() {
        return isEnemy;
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

    @Override
    public ArrayList<GameEntityModule> getModules() {
        return modules;
    }

    @Override
    public ArrayList<GameEntityUpdateModule> getUpdateModules() {
        return updateModules;
    }

    @Override
    public void addModule(GameEntityModule module) {
        this.modules.add(module);
    }

    @Override
    public void addUpdateModule(GameEntityModule module) {
        this.updateModules.add((GameEntityUpdateModule) module);
    }

}
