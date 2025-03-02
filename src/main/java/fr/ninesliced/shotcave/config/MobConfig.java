package fr.ninesliced.shotcave.config;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.*;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityModule;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.ninesliced.shotcave.exception.NotAGameConfigurableEntityException;
import fr.ninesliced.shotcave.exception.NotAGameEntityException;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import fr.ninesliced.shotcave.game.loot.LootTableManager;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.manager.EntityManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.object.entity.GameLivingEntity;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.translation.Text;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Locale;

public class MobConfig implements IMobConfig {
    public static final double HEADSHOT_MULTIPLIER = 1.5;


    public final ArrayList<GameEntityModule> modules = new ArrayList<>();
    public final ArrayList<GameEntityUpdateModule> updateModules = new ArrayList<>();

    public final int damage;
    private final double health;
    private final boolean isInvulnerable;
    private final boolean canDamage;
    private final double speed;
    private final double kbResistance;
    private final double knockback;
    private final double scale;
    private final double stepHeight;
    private final double jumpStrength;
    private final double gravity;
    private final double burnTime;

    private final String name;
    private final String id;
    private final String entityType;
    private final ConfigurationSection section;
    private final boolean isEnemy;
    private final boolean isBaby;
    private final boolean isInvisible;
    private final boolean hasAI;
    private final LootTableContainer lootTable;
    private final String passengerId;
    private final boolean showHP;
    private final boolean showHPAfterDamage;
    private final double range;
    private final boolean isHeadshottable;
    private final boolean isSilent;
    private final boolean requiresHeadshot;
    private final double headSize;
    private final boolean isKillOnPassengerDeath;
    private final boolean hasSaddle;
    private final boolean canDrown;
    private final ArrayList<Element> elements;
    private final ItemStack icon;

    public MobConfig(ConfigurationSection config) {
        this.section = config;

        this.id = config.getCurrentPath();
        this.name = Text.get("enemy." + this.id);
        this.entityType = config.getString("entity-type", "PIG");

        this.isEnemy = config.getBoolean("is-enemy", true);

        this.health = config.getInt("hp", -1);
        this.damage = config.getInt("damage", 1);
        this.speed = config.getDouble("speed", 1.0);
        this.knockback = config.getDouble("knockback", .4);
        this.range = config.getDouble("range", 30.0);
        this.kbResistance = config.getDouble("knockback-resistance", 0.0);
        this.scale = config.getDouble("scale", 1.0);
        this.stepHeight = config.getDouble("step-height", 0.6);
        this.jumpStrength = config.getDouble("jump-strength", 0.42);
        this.gravity = config.getDouble("gravity", 0.08);
        this.burnTime = config.getDouble("burn-time", 0.0);

        this.isInvulnerable = config.getBoolean("is-invulnerable", false);
        this.canDamage = config.getBoolean("can-damage", true);
        this.isBaby = config.getBoolean("is-baby", false);
        this.isInvisible = config.getBoolean("is-invisible", false);
        this.isSilent = config.getBoolean("is-silent", false);
        this.hasSaddle = config.getBoolean("has-saddle", false);
        this.hasAI = config.getBoolean("has-ai", true);
        this.canDrown = config.getBoolean("can-drown", true);

        this.passengerId = config.getString("passenger", null);
        this.isKillOnPassengerDeath = config.getBoolean("kill-on-passenger-death", false);

        this.isHeadshottable = config.getBoolean("is-headshottable", false);
        this.requiresHeadshot = config.getBoolean("requires-headshot", false);
        this.headSize = config.getDouble("head-size", 0.5);

        this.elements = ChemistryManager.getInstance().getElements(config.getStringList("elements"));

        this.showHP = config.getBoolean("show-hp", true);
        this.showHPAfterDamage = config.getBoolean("show-hp-after-damage", false);

        if (config.contains("loot-id")) {
            ConfigurationSection lootConfig = LootTableManager.getLootTableConfigById(config.getString("loot-id"));
            assert lootConfig != null;
            this.lootTable = new LootTableContainer(lootConfig);
        } else {
            LoggerUtil.warning("MobConfig.<init>: No loot table defined for '" +this.id + "'");
            this.lootTable = new LootTableContainer();
        }

        this.icon = config.contains("icon") ? LootTableManager.getItemFromLootEntry(config.getConfigurationSection("icon")) : null;
    }

    public IGameConfigurableEntity spawn(Location loc, IGame game) {
        return spawn(loc, game, false, null);
    }

    public IGameConfigurableEntity spawn(Location loc, IGame game, boolean isImportant) {
        return spawn(loc, game, false, null, isImportant);
    }

    public IGameConfigurableEntity spawn(Location loc, IGame game, IGameEntity summoner) {
        return spawn(loc, game, false, summoner);
    }

    public IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, IGameEntity summoner) {
        return spawn(loc, game, isBoss, summoner, false);
    }

    public IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, IGameEntity summoner, boolean isImportant) {
         if (loc.getWorld() == null)
            return null;

        Entity spawnedEntity = null;
        for (GameEntityModule module : this.modules) {
            spawnedEntity = module.getSpawnedEntity(entityType, loc);
            if (spawnedEntity != null)
                break;
        }

        if (spawnedEntity == null) {
            EntityType type = EntityType.UNKNOWN;
            try {
                type = EntityType.valueOf(entityType.toUpperCase(Locale.ROOT));
            } catch (Exception ignored) {}

            if (type == EntityType.UNKNOWN) {
                if (Shotcave.instance.isPluginEnabled("MythicMobs")) {
                    MythicMob mob = MythicBukkit.inst().getMobManager().getMythicMob(entityType).orElse(null);
                    if (mob != null) {
                        spawnedEntity = mob.spawn(BukkitAdapter.adapt(loc), 1).getEntity().getBukkitEntity();
                    } else {
                        LoggerUtil.warning("MobConfig.spawn: Entity type '" + entityType + "' is not valid");
                        return null;
                    }
                } else {
                    LoggerUtil.warning("MobConfig.spawn: Entity type '" + entityType + "' is not valid");
                    return null;
                }
            } else {
                spawnedEntity = loc.getWorld().spawnEntity(loc, type, false);
            }
        }

        try {
            IGameConfigurableEntity propertiesAssigned = assignProperties(spawnedEntity, game, isBoss, summoner, isImportant);

            // Call the event
            GameEntitySpawnEvent event = new GameEntitySpawnEvent(propertiesAssigned);
            Bukkit.getPluginManager().callEvent(event);

            if (isBoss)
                game.addAllPassengersAsBosses(propertiesAssigned);
            return propertiesAssigned;
        } catch (NotAGameEntityException e) {
            LoggerUtil.warning("MobConfig.spawn: " + e.getMessage());
            return null;
        }
    }

    protected IGameConfigurableEntity assignProperties(Entity entity, IGame game, boolean isBoss, @Nullable IGameEntity summoner, boolean isImportant) throws NotAGameEntityException {
        if (game == null) {
            LoggerUtil.warning("MobConfig.spawn: game is null");
            return null;
        }

        DataContainer dataContainer = new DataContainer(entity);
        dataContainer.setString("game", game.getName());
        dataContainer.setString("type", "enemy");
        dataContainer.setString("id", id);

        dataContainer.setBoolean("can-damage", canDamage);
        dataContainer.setStringArray("effects", new ArrayList<>());

        IGameEntity e = EntityManager.getInstance().getGameEntity(entity);
        if (!(e instanceof IGameConfigurableEntity gameEntity))
            throw new NotAGameConfigurableEntityException("Entity '" + entity.getType() + "' is not a GameEntity");
        gameEntity.getGame().addEntity(gameEntity);

        // Important enemies count towards the enemy count
        gameEntity.setImportant(isImportant);
        gameEntity.setBoss(isBoss);
        if (isImportant) {
            game.addLevelSpawnedMobs(1);
            game.addRemainingMobs(1);
        }

        if (entity instanceof Player)
            return (IGameConfigurableEntity) GameManager.getInstance().getGameEntity(entity);


        ///////////////////////////////////////////////////
        // Return if player
        ///////////////////////////////////////////////////

        // Baby / adult
        if (entity instanceof Ageable ageable) {
            if (this.isBaby)
                ageable.setBaby();
            else
                ageable.setAdult();
        }

        // Invulnerability
        entity.setInvulnerable(this.isInvulnerable);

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

        // Fang summoner
        if (entity instanceof EvokerFangs fangs && summoner instanceof IGameLivingEntity living)
            fangs.setOwner(living.getLivingEntity());

        /////////////////////////////////////////////////////////
        // From this point on, only properties of LivingEntity //
        /////////////////////////////////////////////////////////

        if (!(gameEntity instanceof GameLivingEntity gameLivingEntity))
            return gameEntity;
        LivingEntity livingEnt = gameLivingEntity.getLivingEntity();

        livingEnt.setInvisible(this.isInvisible);
        livingEnt.setAI(this.hasAI);

        gameLivingEntity.setMaxHealth(health);
        gameLivingEntity.setHealth(health);
        gameLivingEntity.setSpeed(speed);
        gameLivingEntity.setDamage(damage);
        gameLivingEntity.setKnockback(knockback);
        gameLivingEntity.setRange(range);
        gameLivingEntity.setShowHealth(showHP);
        gameLivingEntity.setKnockbackResistance(kbResistance);
        gameLivingEntity.setScale(scale);
        gameLivingEntity.setStepHeight(stepHeight);
        gameLivingEntity.setJumpStrength(jumpStrength);
        gameLivingEntity.setGravity(gravity);
        gameLivingEntity.setBurningTime(burnTime);

        // Attack damage
        AttributeInstance attribute = livingEnt.getAttribute(Attribute.ATTACK_DAMAGE);
        if (attribute != null)
            attribute.setBaseValue(damage);

        // Speed
        gameLivingEntity.setBaseSpeed();

        // Range
        attribute = livingEnt.getAttribute(Attribute.FOLLOW_RANGE);
        if (attribute != null)
            attribute.setBaseValue(range);

        livingEnt.setNoDamageTicks(0);
        livingEnt.setMaximumNoDamageTicks(0);
        livingEnt.setNoActionTicks(0);
        livingEnt.setRemoveWhenFarAway(false);

        // Passengers
        if (this.passengerId != null) {
            IMobConfig passengerEnemy = MobConfigManager.getInstance().getMobConfig(this.passengerId);
            if (passengerEnemy != null) {
                IGameConfigurableEntity passenger = passengerEnemy.spawn(entity.getLocation(), game, isBoss, summoner, isImportant);
                entity.addPassenger(passenger.getEntity());
            } else {
                LoggerUtil.warning("MobConfig.spawn: passenger for enemy '" + this.name + "' cannot be found ('" + this.passengerId + "')");
            }
        }

        // Summoned allies lifespan
        if (summoner instanceof IGamePlayer player && gameLivingEntity instanceof IGameAlly ally)
            ally.setSummoner(player);

        gameLivingEntity.updateName();
        if (this.showHP)
            gameLivingEntity.initHPBar();

        return gameLivingEntity;
    }

    public ConfigurationSection getSection() {
        return section;
    }

    @Override
    public boolean isKillOnPassengerDeath() {
        return isKillOnPassengerDeath;
    }

    @Override
    public ItemStack getIcon() {
        return this.icon;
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

    public double getMaxHealth() {
        return health;
    }

    public double getKnockback() {
        return knockback;
    }

    public EntityType getEntityType() {
        return EntityType.valueOf(entityType.toUpperCase(Locale.ROOT));
    }

    public LootTableContainer getLootTable() {
        return lootTable;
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

    public boolean isSilent() {
        return isSilent;
    }

    @Override
    public ArrayList<Element> getElements() {
        return elements;
    }

    public boolean isShowHPAfterDamage() {
        return showHPAfterDamage;
    }

    @Override
    public boolean canDrown() {
        return canDrown;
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

    @Override
    public void loadModule(Class<? extends GameEntityModule> moduleClass) {
        for (GameEntityModule module : this.modules) {
            if (module.getClass().equals(moduleClass)) {
                module.onLoad();
                return;
            }
        }
    }

    @Override
    public boolean hasModule(Class<? extends GameEntityModule> moduleClass) {
        for (GameEntityModule module : this.modules) {
            if (module.getClass().equals(moduleClass))
                return true;
        }
        return false;
    }
}
