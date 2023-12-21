package fr.theobosse.shotcave.config;

import fr.theobosse.shotcave.api.chemistry.Element;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameAlly;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.exception.NotAGameEntityException;
import fr.theobosse.shotcave.game.loot.LootTableContainer;
import fr.theobosse.shotcave.game.loot.LootTableManager;
import fr.theobosse.shotcave.manager.ChemistryManager;
import fr.theobosse.shotcave.manager.EntityManager;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.object.entity.GameLivingEntity;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

public class MobConfig implements IMobConfig {
    public static final double HEADSHOT_MULTIPLIER = 1.5;


    public final ArrayList<GameEntityModule> modules = new ArrayList<>();
    public final ArrayList<GameEntityUpdateModule> updateModules = new ArrayList<>();

    public final int damage;
    private final double health;
    private final boolean isInvulnerable;
    private final double speed;
    private final String name;
    private final String id;
    private final EntityType entityType;
    private final ConfigurationSection section;
    private final boolean isEnemy;
    private final boolean isBaby;
    private final boolean isInvisible;
    private final boolean hasAI;
    private final LootTableContainer lootTable;
    private final double knockback;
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
    private final ArrayList<Element> elements;
    private final ItemStack icon;

    public MobConfig(ConfigurationSection config) {
        Particle particleValue;
        this.section = config;

        this.id = config.getCurrentPath();
        this.name = Text.get("enemy." + this.id);
        this.entityType = EntityType.valueOf(config.getString("entity-type", "PIG").toUpperCase());

        this.isEnemy = config.getBoolean("is-enemy", true);

        this.health = config.getInt("hp", -1);
        this.damage = config.getInt("damage", 1);
        this.speed = config.getDouble("speed", 1.0);
        this.knockback = config.getDouble("knockback", .4);
        this.range = config.getDouble("range", 30.0);

        this.isInvulnerable = config.getBoolean("is-invulnerable", false);
        this.isBaby = config.getBoolean("is-baby", false);
        this.isInvisible = config.getBoolean("is-invisible", false);
        this.isSilent = config.getBoolean("is-silent", false);
        this.hasSaddle = config.getBoolean("has-saddle", false);
        this.hasAI = config.getBoolean("has-ai", true);

        this.passengerId = config.getString("passenger", null);
        this.isKillOnPassengerDeath = config.getBoolean("kill-on-passenger-death", false);

        this.isHeadshottable = config.getBoolean("is-headshottable", false);
        this.requiresHeadshot = config.getBoolean("requires-headshot", false);
        this.headSize = config.getDouble("head-size", 0.25);

        this.elements = ChemistryManager.getElementsStatic(config.getStringList("elements"));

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

    public IGameConfigurableEntity spawn(Location loc, IGame game, LivingEntity summoner) {
        return spawn(loc, game, false, summoner);
    }

    public IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner) {
        return spawn(loc, game, isBoss, summoner, false);
    }

    public IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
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
            IGameConfigurableEntity propertiesAssigned = assignProperties(spawnedEntity, game, isBoss, summoner, isImportant);

            // Call the event
            GameEntitySpawnEvent event = new GameEntitySpawnEvent(propertiesAssigned);
            Bukkit.getPluginManager().callEvent(event);

            if (isBoss)
                game.addAllPassengersAsBosses(propertiesAssigned);
            return propertiesAssigned;
        } catch (NotAGameEntityException e) {
            LoggerUtil.warning("Enemy.spawn: " + e.getMessage());
            return null;
        }
    }

    protected IGameConfigurableEntity assignProperties(Entity entity, IGame game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) throws NotAGameEntityException {
        DataContainer dataContainer = new DataContainer(entity);

        dataContainer.setString("type", "enemy");
        dataContainer.setString("id", id);
        dataContainer.setDouble("health", health);
        dataContainer.setDouble("max-health", health);
        dataContainer.setBoolean("is-boss", isBoss);
        dataContainer.setBoolean("show-hp", this.showHP);
        dataContainer.setBoolean("has-shown-hp", false);

        dataContainer.setBoolean("is-shooter", false);
        dataContainer.setInt("gun-cooldown", 0);

        dataContainer.setStringArray("effects", new ArrayList<>());

        dataContainer.setBoolean("is-alive", true);
        if (game != null) {
            dataContainer.setString("game", game.getHost().getName());
        } else {
            dataContainer.setString("game", "[null]");
        }

        ///////////////////////////////////////////////////
        // Return if player
        ///////////////////////////////////////////////////
        if (entity instanceof Player)
            return (IGameConfigurableEntity) ShotcaveGameManager.getGameEntityStatic(entity);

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
        if (entity instanceof EvokerFangs fangs && summoner != null) {
            fangs.setOwner(summoner);
        }

        // Important enemies count towards the enemy count
        dataContainer.setBoolean("is-important", isImportant);
        if (game != null && isImportant) {
            game.addLevelSpawnedMobs(1);
            game.addRemainingMobs(1);
        }

        if (this.showHPAfterDamage) {
            dataContainer.setBoolean("has-shown-hp", false);
        }

        /////////////////////////////////////////////////////////
        // From this point on, only properties of LivingEntity //
        /////////////////////////////////////////////////////////

        IGameEntity gameEntity = EntityManager.getGameEntityStatic(entity);
        if (gameEntity == null)
            throw new NotAGameEntityException("Entity '" + entity.getType() + "' is not a GameEntity");
        gameEntity.getGame().addEntity(gameEntity);

        if (!(gameEntity instanceof GameLivingEntity gameLivingEntity))
            return (IGameConfigurableEntity) gameEntity;
        LivingEntity livingEnt = gameLivingEntity.getLivingEntity();

        livingEnt.setInvisible(this.isInvisible);
        livingEnt.setAI(this.hasAI);

        // Attack damage
        AttributeInstance attribute = livingEnt.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE);
        if (attribute != null)
            attribute.setBaseValue(damage);

        // Speed
        gameLivingEntity.setBaseSpeed();

        // Range
        attribute = livingEnt.getAttribute(Attribute.GENERIC_FOLLOW_RANGE);
        if (attribute != null)
            attribute.setBaseValue(range);

        livingEnt.setNoDamageTicks(0);
        livingEnt.setMaximumNoDamageTicks(0);
        livingEnt.setNoActionTicks(0);
        livingEnt.setRemoveWhenFarAway(false);

        // Passengers
        if (this.passengerId != null) {
            IMobConfig passengerEnemy = MobConfigManager.getMobConfigStatic(this.passengerId);
            if (passengerEnemy != null) {
                IGameConfigurableEntity passenger = passengerEnemy.spawn(entity.getLocation(), game, isBoss, summoner, isImportant);
                entity.addPassenger(passenger.getEntity());
            } else {
                LoggerUtil.warning("Enemy.spawn: passenger for enemy '" + this.name + "' cannot be found ('" + this.passengerId + "')");
            }
        }

        // Summoned allies lifespan
        if (summoner instanceof Player player && gameLivingEntity instanceof IGameAlly ally)
            ally.setSummoner(ShotcaveGameManager.getGamePlayerStatic(player));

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
        return entityType;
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
