package fr.ninesliced.shotcave;

import fr.ninesliced.shotcave.api.IShotcave;
import fr.ninesliced.shotcave.api.game.EndCause;
import fr.ninesliced.shotcave.api.generation.generator.Generator;
import fr.ninesliced.shotcave.api.generation.rooms.IRoomBlock;
import fr.ninesliced.shotcave.api.manager.*;
import fr.ninesliced.shotcave.command.*;
import fr.ninesliced.shotcave.command.shotcave.CommandBuilder;
import fr.ninesliced.shotcave.command.shotcave.ShotCaveCommand;
import fr.ninesliced.shotcave.event.*;
import fr.ninesliced.shotcave.game.GameStructure;
import fr.ninesliced.shotcave.generation.Level;
import fr.ninesliced.shotcave.generation.generator.Snake;
import fr.ninesliced.shotcave.generation.roomblock.LootcrateBlock;
import fr.ninesliced.shotcave.generation.roomblock.ShopDisplayBlock;
import fr.ninesliced.shotcave.generation.roomblock.SkullBlock;
import fr.ninesliced.shotcave.generation.roomblock.SpawnerBlock;
import fr.ninesliced.shotcave.manager.*;
import fr.ninesliced.shotcave.object.module.*;
import fr.ninesliced.shotcave.object.module.actions.*;
import fr.ninesliced.shotcave.object.module.actions.bullet.HSVBulletModule;
import fr.ninesliced.shotcave.object.module.actions.bullet.RGBBulletModule;
import fr.ninesliced.shotcave.object.module.actions.entity.*;
import fr.ninesliced.shotcave.object.module.branches.*;
import fr.ninesliced.shotcave.object.module.events.bullet.*;
import fr.ninesliced.shotcave.object.module.events.entity.*;
import fr.ninesliced.shotcave.object.module.events.player.*;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.UIManager;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class Shotcave extends JavaPlugin implements IShotcave {

    public static Shotcave instance;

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
        Configs.register("bullets");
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
        ChemistryManager.getInstance().load();
        CollectibleManager.getInstance().load();
        ArmorManager.getInstance().load();
        MobConfigManager.getInstance().load();
        BulletManager.getInstance().load();
        WeaponConfigManager.getInstance().load();
        LootCrateManager.getInstance().load();

        Level.load();
        GameStructure.load();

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
        pm.registerEvents(new GamePlayerModuleEvent(), this);
        pm.registerEvents(new GameBulletModuleEvent(), this);

        UIManager.load();

        // ENTITY MODULES
        loadGameEntityModules();

        // REMOVEME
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
        GameManager.getInstance().getGames().values().stream().toList()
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
        GameModuleManager manager = GameModuleManager.getInstance();

        // BRANCHES
        manager.addModule("time-phases", TimePhaseEntityModule.class);
        manager.addModule("health-phases", HealthPhaseEntityModule.class);
        manager.addModule("branch", BranchEntityModule.class);
        manager.addModule("if", IfEntityModule.class);
        manager.addModule("for", ForModule.class);
        manager.addModule("while", WhileEntityModule.class);

        // EVENTS
        // ENTITY EVENTS
        manager.addModule("on-death", OnDeathEntityModule.class);
        manager.addModule("on-damage", OnDamageEntityModule.class);
        manager.addModule("on-spawn", OnSpawnEntityModule.class);
        manager.addModule("on-damage-player", OnDamagePlayerEntityModule.class);
        manager.addModule("on-damaged", OnDamagedEntityModule.class);
        manager.addModule("on-retarget", OnRetargetEntityModule.class);
        manager.addModule("on-update", OnUpdateEntityModule.class);
        manager.addModule("on-nearby-ally", OnNearbyAllyEntityModule.class);
        manager.addModule("on-nearby-enemy", OnNearbyEnemyEntityModule.class);
        manager.addModule("on-nearby-player", OnNearbyPlayerEntityModule.class);

        // PLAYER EVENTS
        manager.addModule("on-buy", OnBuyPlayerModule.class);
        manager.addModule("on-drop", OnDropPlayerModule.class);
        manager.addModule("on-pickup", OnPickupPlayerModule.class);
        manager.addModule("on-faint", OnFaintPlayerModule.class);
        manager.addModule("on-revive", OnRevivePlayerModule.class);
        manager.addModule("on-reviving", OnRevivingPlayerModule.class);
        manager.addModule("on-kill", OnKillPlayerModule.class);
        manager.addModule("on-open-door", OnOpenDoorPlayerModule.class);
        manager.addModule("on-open-crate", OnOpenCratePlayerModule.class);
        manager.addModule("on-shoot", OnShootPlayerModule.class);

        // BULLET EVENTS
        manager.addModule("on-travel", OnTravelBulletModule.class);
        manager.addModule("on-hit", OnHitBulletModule.class);
        manager.addModule("on-hit-entity", OnHitEntityBulletModule.class);
        manager.addModule("on-hit-block", OnHitBlockBulletModule.class);
        manager.addModule("on-shoot", OnShootBulletModule.class);
        manager.addModule("on-expire", OnExpireBulletModule.class);

        // UTILS
        manager.addModule("var", VariableEntityModule.class);
        manager.addModule("random", RandomEntityModule.class);
        manager.addModule("delay", DelayEntityModule.class);
        manager.addModule("size", SizeEntityModule.class);
        manager.addModule("color", ColorableEntityModule.class);
        manager.addModule("bee", BeeEntityModule.class);
        manager.addModule("block-display", BlockDisplayEntityModule.class);
        manager.addModule("item-display", ItemDisplayEntityModule.class);
        manager.addModule("drop", DropEntityModule.class);
        manager.addModule("remove", RemoveEntityModule.class);
        manager.addModule("kill", KillEntityModule.class);
        manager.addModule("heal", HealEntityModule.class);
        manager.addModule("damage", DamageEntityModule.class);
        manager.addModule("explosion", ExplosionEntityModule.class);
        manager.addModule("sound", SoundEntityModule.class);
        manager.addModule("on-ground", OnGroundEntityModule.class);
        manager.addModule("following-block-display", FollowingBlockDisplayEntityModule.class);
        manager.addModule("hsv", HSVBulletModule.class);
        manager.addModule("rgb", RGBBulletModule.class);
        manager.addModule("ricochet", RicochetModule.class);

        // SKILLS
        manager.addModule("explosive", ExplosiveEntityModule.class);
        manager.addModule("angry", AngryEntityModule.class);
        manager.addModule("metamorphosis", MetamorphosisEntityModule.class);
        manager.addModule("fire-trail", FireTrailEntityModule.class);
        manager.addModule("leap", LeapEntityModule.class);
        manager.addModule("shoot", ShootEntityModule.class);
        manager.addModule("circular-shoot", CircularShootEntityModule.class);
        manager.addModule("spherical-shoot", SphericalShootEntityModule.class);
        manager.addModule("spawn", SpawnEntityModule.class);
        manager.addModule("player-spawn", SpawnAtPlayerEntityModule.class);
        manager.addModule("cloud", CloudEntityModule.class);
        manager.addModule("particle", ParticleEntityModule.class);
        manager.addModule("effect", EffectEntityModule.class);
        manager.addModule("lifespan", LifespanEntityModule.class);
        manager.addModule("speed", SpeedEntityModule.class);
        manager.addModule("equipment", EquipmentEntityModule.class);
        manager.addModule("adaptive", AdaptiveEntityModule.class);
        manager.addModule("broadcast", BroadcastEntityModule.class);
        manager.addModule("boss-room-water-level", BossRoomWaterLevelEntityModule.class);
        manager.addModule("external-call", ExternalCallEntityModule.class);

        // LOAD
        manager.load();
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
        GeneratorManager.getInstance().addGenerator(name, generator);
    }

    public void registerRoomBlock(IRoomBlock roomBlock) {
        RoomBlockManager.getInstance().register(roomBlock);
    }

    public boolean isPluginEnabled(String plugin) {
        return getServer().getPluginManager().isPluginEnabled(plugin);
    }

    @Override
    public IChemistryManager getChemistryManager() {
        return ChemistryManager.getInstance();
    }

    @Override
    public IEntityManager getEntityManager() {
        return EntityManager.getInstance();
    }

    @Override
    public IGameModuleManager getGameEntityModuleManager() {
        return GameModuleManager.getInstance();
    }

    @Override
    public IGameManager getGameManager() {
        return GameManager.getInstance();
    }

    @Override
    public IGeneratorManager getGeneratorManager() {
        return GeneratorManager.getInstance();
    }

    @Override
    public IMobConfigManager getMobConfigManager() {
        return MobConfigManager.getInstance();
    }

    @Override
    public IRoomBlockManager getRoomBlockManager() {
        return RoomBlockManager.getInstance();
    }

    @Override
    public IWeaponConfigManager getWeaponConfigManager() {
        return WeaponConfigManager.getInstance();
    }

    public void load() {
        // Reload config files
        Configs.load();

        // Reload all util classes
        Text.load();
        CollectibleManager.getInstance().load();
        ArmorManager.getInstance().load();
        MobConfigManager.getInstance().load();
        BulletManager.getInstance().load();
        WeaponConfigManager.getInstance().load();
        LootCrateManager.getInstance().load();

        Level.load();
        GameStructure.load();

        GameModuleManager.getInstance().load();
    }
}
