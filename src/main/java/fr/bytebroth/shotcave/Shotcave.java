package fr.bytebroth.shotcave;

import fr.bytebroth.shotcave.api.IShotcave;
import fr.bytebroth.shotcave.api.game.EndCause;
import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.generation.generator.Generator;
import fr.bytebroth.shotcave.api.generation.rooms.IRoomBlock;
import fr.bytebroth.shotcave.api.manager.*;
import fr.bytebroth.shotcave.api.object.entity.IGameEntity;
import fr.bytebroth.shotcave.command.*;
import fr.bytebroth.shotcave.command.shotcave.CommandBuilder;
import fr.bytebroth.shotcave.command.shotcave.ShotCaveCommand;
import fr.bytebroth.shotcave.config.PluginConfig;
import fr.bytebroth.shotcave.event.*;
import fr.bytebroth.shotcave.game.GameStructure;
import fr.bytebroth.shotcave.generation.Level;
import fr.bytebroth.shotcave.generation.generator.Snake;
import fr.bytebroth.shotcave.generation.roomblock.LootcrateBlock;
import fr.bytebroth.shotcave.generation.roomblock.ShopDisplayBlock;
import fr.bytebroth.shotcave.generation.roomblock.SkullBlock;
import fr.bytebroth.shotcave.generation.roomblock.SpawnerBlock;
import fr.bytebroth.shotcave.manager.*;
import fr.bytebroth.shotcave.object.entity.module.*;
import fr.bytebroth.shotcave.object.entity.module.actions.*;
import fr.bytebroth.shotcave.object.entity.module.branches.*;
import fr.bytebroth.shotcave.object.entity.module.events.*;
import fr.bytebroth.shotcave.object.entity.module.events.AngryEntityModule;
import fr.bytebroth.shotcave.object.entity.module.branches.DelayEntityModule;
import fr.bytebroth.shotcave.object.entity.module.branches.ExternalCallEntityModule;
import fr.bytebroth.shotcave.object.entity.module.branches.RandomEntityModule;
import fr.bytebroth.shotcave.object.lootcrate.LootCrateManager;
import fr.bytebroth.shotcave.tool.Configs;
import fr.bytebroth.shotcave.tool.DataContainer;
import fr.bytebroth.shotcave.tool.LoggerUtil;
import fr.bytebroth.shotcave.translation.Text;
import fr.bytebroth.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Objects;
import java.util.UUID;

public final class Shotcave extends JavaPlugin implements IShotcave {

    public static Shotcave instance;

    private final IGameManager gameManager = new GameManager();
    private final IEntityManager entityManager = new EntityManager();
    private final IChemistryManager chemistryManager = new ChemistryManager();
    private final IGeneratorManager generatorManager = new GeneratorManager();
    private final IMobConfigManager mobConfigManager = new MobConfigManager();
    private final IRoomBlockManager roomBlockManager = new RoomBlockManager();
    private final IWeaponConfigManager weaponConfigManager = new WeaponConfigManager();
    private final IGameEntityModuleManager gameEntityModuleManager = new GameEntityModuleManager();

    @Override
    public void onEnable() {
        instance = this;
        PluginManager pm = getServer().getPluginManager();

        // ROOM BLOCKS
        registerRoomBlock(new ShopDisplayBlock());
        registerRoomBlock(new SpawnerBlock());
        registerRoomBlock(new LootcrateBlock());
        registerRoomBlock(new SkullBlock());

        // GENERATORS
        addGenerator("SNAKE", Snake.class);

        // CONFIGS
        Configs.register("config");
        Configs.register("weapons");
        Configs.register("armors");
        Configs.register("entities");
        Configs.register("loottables");
        Configs.register("levels");
        Configs.register("lootcrates");
        Configs.register("games");
        Configs.register("chemistry/elements");
        Configs.register("chemistry/reactions");
        Configs.register("chemistry/effects");
        Configs.register("feedback");
        Configs.register("collectibles");
        Configs.register("manual");
        Text.registerTranslations();
        Configs.load();


        // LOAD CLASSES
        Text.load();
        ChemistryManager.load();
        CollectibleManager.load();
        ArmorManager.load();
        MobConfigManager.load();
        WeaponConfigManager.load();
        LootCrateManager.load();
        Level.load();
        GameStructure.load();

        PluginConfig.load();

        // Setup commands
        setupShotCaveCommand();

        // COMMANDS
        Objects.requireNonNull(getCommand("shotcave")).setExecutor(new ShotCaveCommand());
        Objects.requireNonNull(getCommand("test")).setExecutor(new TestCommand());

        // EVENTS
        pm.registerEvents(new BlockGameEvent(), this);
        pm.registerEvents(new GamePlayerEvent(), this);
        pm.registerEvents(new InventoryEvent(), this);
        pm.registerEvents(new GhostEvent(), this);
        pm.registerEvents(new LootCrateEvent(), this);
        pm.registerEvents(new EntityEvent(), this);
        pm.registerEvents(new WeaponEvent(), this);
        pm.registerEvents(new ProjectileLandingEvent(), this);
        pm.registerEvents(new TeleportEvent(), this);
        pm.registerEvents(new RetargetEvent(), this);
        pm.registerEvents(new ItemEvent(), this);
        pm.registerEvents(new GameEntityModuleEvent(), this);

        UIManager.load();

        // ENTITY MODULES
        loadGameEntityModules();
//
//        // REMOVEME
//        Bukkit.getScheduler().runTaskTimer(this, () -> {
//            Bukkit.getOnlinePlayers().forEach(onlinePlayer -> {
//                onlinePlayer.getWorld().getEntities().forEach(entity -> {
//                    if (entity.getType().equals(EntityType.PLAYER)) {
//                        return;
//                    }
//                    IGameEntity gameEntity = GameManager.getGameEntityStatic(entity);
//                    DataContainer data = new DataContainer(entity);
//                    String name = "";
//                    if (gameEntity == null) {
//                        name = "not a gameEntity";
//                        IGameEntity testGameEntity = GameManager.getGameEntityStatic(entity);
//                    } else {
//                        name = "gameEnt@" + gameEntity.getGame().removemeGetCreationDate();
//                    }
//                    name += " / dataCont.game=" + (data.containsString("removemegame") ? data.getString("removemegame") : "none");
//                    entity.setCustomName(name);
//                });
//
//                IGame game = GameManager.getGameStatic(onlinePlayer);
//                if (game == null) {
//                    return;
//                }
//                HashMap<UUID, IGameEntity> map = game.getEntitiesMap();
//                assert map == map;
//            });
//        }, 10, 10);
    }

    @Override
    public void onDisable() {
        gameManager.getGames().values().stream().toList()
            .forEach(game ->
                game.end(true, EndCause.SERVER_SHUTDOWN)
            );
    }

    private void setupShotCaveCommand() {
        registerNewCommand("help", new HelpCommand());
        registerNewCommand("weapon", new WeaponCommand());
        registerNewCommand("armor", new ArmorCommand());
        registerNewCommand("ammo", new AmmoCommand());
        registerNewCommand("mob", new MobCommand());
        registerNewCommand("lootcrate", new LootCrateCommand());
        registerNewCommand("health", new HealthCommand());
        registerNewCommand("money", new MoneyCommand());
        registerNewCommand("feed", new FeedCommand());
        registerNewCommand("spawner", new SpawnerCommand(), new MobCommand());
        registerNewCommand("room", new RoomCommand());
        registerNewCommand("purge", new PurgeCommand());
        registerNewCommand("game", new GameCommand());
        registerNewCommand("player", new PlayerCommand());
        registerNewCommand("reload", new ReloadCommand());
        registerNewCommand("language", new LanguageCommand());
        registerNewCommand("shopdisplay", new ShopDisplayCommand());
        registerNewCommand("key", new KeyCommand());
        registerNewCommand("loottable", new LootTableCommand());
        registerNewCommand("chem", new ChemCommand());
        registerNewCommand("credits", new CreditsCommand());
        registerNewCommand("feedback", new FeedbackCommand());
        registerNewCommand("manual", new ManualCommand());
        registerNewCommand("browse", new BrowseCommand());
    }

    private void loadGameEntityModules() {
        // BRANCHES
        GameEntityModuleManager.addModuleStatic("time-phases", TimePhaseEntityModule.class);
        GameEntityModuleManager.addModuleStatic("health-phases", HealthPhaseEntityModule.class);
        GameEntityModuleManager.addModuleStatic("branch", BranchEntityModule.class);
        GameEntityModuleManager.addModuleStatic("if", IfEntityModule.class);
        GameEntityModuleManager.addModuleStatic("for", ForEntityModule.class);
        GameEntityModuleManager.addModuleStatic("while", WhileEntityModule.class);

        // EVENTS
        GameEntityModuleManager.addModuleStatic("on-death", OnDeathEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-damage", OnDamageEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-spawn", OnSpawnEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-damage-player", OnDamagePlayerEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-damaged", OnDamagedEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-retarget", OnRetargetEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-update", OnUpdateEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-nearby-ally", OnNearbyAllyEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-nearby-enemy", OnNearbyEnemyEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-nearby-player", OnNearbyPlayerEntityModule.class);

        // UTILS
        GameEntityModuleManager.addModuleStatic("var", VariableEntityModule.class);
        GameEntityModuleManager.addModuleStatic("random", RandomEntityModule.class);
        GameEntityModuleManager.addModuleStatic("delay", DelayEntityModule.class);
        GameEntityModuleManager.addModuleStatic("climbless", ClimblessEntityModule.class);
        GameEntityModuleManager.addModuleStatic("size", SizeEntityModule.class);
        GameEntityModuleManager.addModuleStatic("color", ColorableEntityModule.class);
        GameEntityModuleManager.addModuleStatic("bee", BeeEntityModule.class);
        GameEntityModuleManager.addModuleStatic("dolphin", DolphinEntityModule.class);
        GameEntityModuleManager.addModuleStatic("block-display", BlockDisplayEntityModule.class);
        GameEntityModuleManager.addModuleStatic("item-display", ItemDisplayEntityModule.class);
        GameEntityModuleManager.addModuleStatic("drop", DropEntityModule.class);
        GameEntityModuleManager.addModuleStatic("remove", RemoveEntityModule.class);
        GameEntityModuleManager.addModuleStatic("kill", KillEntityModule.class);
        GameEntityModuleManager.addModuleStatic("heal", HealEntityModule.class);
        GameEntityModuleManager.addModuleStatic("damage", DamageEntityModule.class);
        GameEntityModuleManager.addModuleStatic("explosion", ExplosionEntityModule.class);
        GameEntityModuleManager.addModuleStatic("sound", SoundEntityModule.class);
        GameEntityModuleManager.addModuleStatic("on-ground", OnGroundEntityModule.class);
        GameEntityModuleManager.addModuleStatic("following-block-display", FollowingBlockDisplayEntityModule.class);

        // SKILLS
        GameEntityModuleManager.addModuleStatic("explosive", ExplosiveEntityModule.class);
        GameEntityModuleManager.addModuleStatic("angry", AngryEntityModule.class);
        GameEntityModuleManager.addModuleStatic("metamorphosis", MetamorphosisEntityModule.class);
        GameEntityModuleManager.addModuleStatic("fire-trail", FireTrailEntityModule.class);
        GameEntityModuleManager.addModuleStatic("leap", LeapEntityModule.class);
        GameEntityModuleManager.addModuleStatic("shoot", ShootEntityModule.class);
        GameEntityModuleManager.addModuleStatic("circular-shoot", CircularShootEntityModule.class);
        GameEntityModuleManager.addModuleStatic("spherical-shoot", SphericalShootEntityModule.class);
        GameEntityModuleManager.addModuleStatic("spawn", SpawnEntityModule.class);
        GameEntityModuleManager.addModuleStatic("player-spawn", SpawnAtPlayerEntityModule.class);
        GameEntityModuleManager.addModuleStatic("cloud", CloudEntityModule.class);
        GameEntityModuleManager.addModuleStatic("particle", ParticleEntityModule.class);
        GameEntityModuleManager.addModuleStatic("effect", EffectEntityModule.class);
        GameEntityModuleManager.addModuleStatic("lifespan", LifespanEntityModule.class);
        GameEntityModuleManager.addModuleStatic("speed", SpeedEntityModule.class);
        GameEntityModuleManager.addModuleStatic("equipment", EquipmentEntityModule.class);
        GameEntityModuleManager.addModuleStatic("adaptive", AdaptiveEntityModule.class);
        GameEntityModuleManager.addModuleStatic("broadcast", BroadcastEntityModule.class);
        GameEntityModuleManager.addModuleStatic("boss-room-water-level", BossRoomWaterLevelEntityModule.class);
        GameEntityModuleManager.addModuleStatic("external-call", ExternalCallEntityModule.class);

        // LOAD
        GameEntityModuleManager.load();
    }

    public void registerNewCommand(String name, CommandExecutor executor) {
        CommandBuilder builder = new CommandBuilder(name)
                .setUsage("command." + name + ".usage")
                .setDescription("command." + name + ".description")
                .setPermission("command.shotcave." + name)
                .setCommandExecutor(executor);

        if (executor instanceof TabCompleter)
            builder.setTabCompleter((TabCompleter) executor);

        ShotCaveCommand.registerCommand(builder);
    }

    public void registerNewCommand(String name, CommandExecutor executor, TabCompleter tabCompleter) {
        CommandBuilder builder = new CommandBuilder(name)
                .setUsage("command." + name + ".usage")
                .setDescription("command." + name + ".description")
                .setPermission("command.shotcave." + name)
                .setCommandExecutor(executor)
                .setTabCompleter(tabCompleter);

        ShotCaveCommand.registerCommand(builder);
    }

    public void addGenerator(String name, Class<? extends Generator> generator) {
        GeneratorManager.addGeneratorStatic(name, generator);
    }

    public void registerRoomBlock(IRoomBlock roomBlock) {
        RoomBlockManager.registerStatic(roomBlock);
    }

    @Override
    public IChemistryManager getChemistryManager() {
        return chemistryManager;
    }

    @Override
    public IEntityManager getEntityManager() {
        return entityManager;
    }

    @Override
    public IGameEntityModuleManager getGameEntityModuleManager() {
        return gameEntityModuleManager;
    }

    @Override
    public IGameManager getGameManager() {
        return gameManager;
    }

    @Override
    public IGeneratorManager getGeneratorManager() {
        return generatorManager;
    }

    @Override
    public IMobConfigManager getMobConfigManager() {
        return mobConfigManager;
    }

    @Override
    public IRoomBlockManager getRoomBlockManager() {
        return roomBlockManager;
    }

    @Override
    public IWeaponConfigManager getWeaponConfigManager() {
        return weaponConfigManager;
    }

    public void load() {
        // Reload config files
        Configs.load();

        // Reload all util classes
        Text.load();
        CollectibleManager.load();
        ArmorManager.load();
        MobConfigManager.load();
        WeaponConfigManager.load();
        LootCrateManager.load();
        Level.load();
        GameStructure.load();
        GameEntityModuleManager.load();

        PluginConfig.load();
    }
}
