package fr.ninesliced.shotcave;

import fr.ninesliced.shotcave.api.IShotcave;
import fr.ninesliced.shotcave.api.game.EndCause;
import fr.ninesliced.shotcave.api.generation.generator.Generator;
import fr.ninesliced.shotcave.api.generation.rooms.IRoomBlock;
import fr.ninesliced.shotcave.api.manager.*;
import fr.ninesliced.shotcave.command.*;
import fr.ninesliced.shotcave.command.shotcave.CommandBuilder;
import fr.ninesliced.shotcave.command.shotcave.ShotCaveCommand;
import fr.ninesliced.shotcave.database.Database;
import fr.ninesliced.shotcave.listener.*;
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
import fr.ninesliced.shotcave.object.module.actions.lootcrate.OpenLootCrateModule;
import fr.ninesliced.shotcave.object.module.branches.*;
import fr.ninesliced.shotcave.object.module.events.bullet.*;
import fr.ninesliced.shotcave.object.module.events.effect.OnEffectApplyModule;
import fr.ninesliced.shotcave.object.module.events.effect.OnEffectRemoveModule;
import fr.ninesliced.shotcave.object.module.events.effect.OnEffectTickModule;
import fr.ninesliced.shotcave.object.module.events.effect.OnReactionTriggerModule;
import fr.ninesliced.shotcave.object.module.events.entity.*;
import fr.ninesliced.shotcave.object.module.events.lootcrate.OnLootCrateOpenModule;
import fr.ninesliced.shotcave.object.module.events.player.*;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.Laser;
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
        Configs.register("armor-sets");
        Configs.register("chemistry/elements");
        Configs.register("chemistry/reactions");
        Configs.register("chemistry/effects");
        Configs.register("feedback");
        Configs.register("collectibles");
        Configs.register("manual");
        Text.registerTranslations();
        Configs.load();

        // DATABASE
        Database.getInstance();

        // LOAD CLASSES
        Text.load();
        ChemistryManager.getInstance().load();
        CollectibleManager.getInstance().load();
        ArmorManager.getInstance().load();
        MobConfigManager.getInstance().load();
        BulletManager.getInstance().load();
        WeaponManager.getInstance().load();
        LootCrateManager.getInstance().load();

        Level.load();
        GameStructure.load();

        // Setup commands
        setupShotCaveCommand();

        // COMMANDS
        Objects.requireNonNull(getCommand("shotcave")).setExecutor(new ShotCaveCommand());
        Objects.requireNonNull(getCommand("test")).setExecutor(new TestCommand());

        // EVENTS
        pm.registerEvents(new BlockGameListener(), this);
        pm.registerEvents(new GamePlayerListener(), this);
        pm.registerEvents(new InventoryListener(), this);
        pm.registerEvents(new GhostListener(), this);
        pm.registerEvents(new LootCrateListener(), this);
        pm.registerEvents(new EntityListener(), this);
        pm.registerEvents(new WeaponListener(), this);
        pm.registerEvents(new ProjectileLandingListener(), this);
        pm.registerEvents(new TeleportListener(), this);
        pm.registerEvents(new RetargetListener(), this);
        pm.registerEvents(new ItemListener(), this);
        pm.registerEvents(new GameEntityModuleListener(), this);
        pm.registerEvents(new GamePlayerModuleListener(), this);
        pm.registerEvents(new GameBulletModuleListener(), this);
        pm.registerEvents(new GameLootCrateModuleListener(), this);
        pm.registerEvents(new GameEffectModuleListener(), this);
        pm.registerEvents(new ArmorSetListener(), this);
        pm.registerEvents(new PlayerStatsListener(), this);

        UIManager.load();

        // ENTITY MODULES
        loadGameEntityModules();
    }

    @Override
    public void onDisable() {
        Laser.stopAll();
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
        registerNewCommand("stats", new StatsCommand());
    }

    private void loadGameEntityModules() {
        ModuleManager manager = ModuleManager.getInstance();

        // BRANCHES
        manager.addModule("time-phases", TimePhaseEntityModule.class);
        manager.addModule("health-phases", HealthPhaseEntityModule.class);
        manager.addModule("branch", BranchEntityModule.class);
        manager.addModule("if", IfEntityModule.class);
        manager.addModule("for", ForModule.class);
        manager.addModule("while", WhileEntityModule.class);
        manager.addModule("random", RandomEntityModule.class);
        manager.addModule("delay", DelayEntityModule.class);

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

        // LOOTCRATE EVENTS
        manager.addModule("on-open", OnLootCrateOpenModule.class);

        // EFFECT EVENTS
        manager.addModule("on-apply", OnEffectApplyModule.class);
        manager.addModule("on-remove", OnEffectRemoveModule.class);
        manager.addModule("on-tick", OnEffectTickModule.class);
        manager.addModule("on-trigger", OnReactionTriggerModule.class);

        // UTILS
        manager.addModule("var", VariableModule.class);
        manager.addModule("size", SizeEntityModule.class);
        manager.addModule("color", ColorableEntityModule.class);
        manager.addModule("bee", BeeEntityModule.class);
        manager.addModule("block-display", BlockDisplayEntityModule.class);
        manager.addModule("item-display", ItemDisplayEntityModule.class);
        manager.addModule("drop", DropModule.class);
        manager.addModule("remove", RemoveModule.class);
        manager.addModule("kill", KillEntityModule.class);
        manager.addModule("heal", HealEntityModule.class);
        manager.addModule("damage", DamageEntityModule.class);
        manager.addModule("explosion", ExplosionModule.class);
        manager.addModule("sound", SoundModule.class);
        manager.addModule("on-ground", OnGroundEntityModule.class);
        manager.addModule("following-block-display", FollowingBlockDisplayEntityModule.class);
        manager.addModule("hsv", HSVBulletModule.class);
        manager.addModule("rgb", RGBBulletModule.class);
        manager.addModule("ricochet", RicochetModule.class);
        manager.addModule("open", OpenLootCrateModule.class);

        // SKILLS
        manager.addModule("explosive", ExplosiveEntityModule.class);
        manager.addModule("angry", AngryEntityModule.class);
        manager.addModule("metamorphosis", MetamorphosisEntityModule.class);
        manager.addModule("fire-trail", FireTrailEntityModule.class);
        manager.addModule("leap", LeapEntityModule.class);
        manager.addModule("shoot", ShootModule.class);
        manager.addModule("circular-shoot", CircularShootModule.class);
        manager.addModule("spherical-shoot", SphericalShootModule.class);
        manager.addModule("spawn", SpawnModule.class);
        manager.addModule("player-spawn", SpawnAtPlayerModule.class);
        manager.addModule("cloud", CloudEntityModule.class);
        manager.addModule("particle", ParticleModule.class);
        manager.addModule("add-potion-effect", AddPotionEffectEntityModule.class);
        manager.addModule("remove-potion-effect", RemovePotionEffectEntityModule.class);
        manager.addModule("clear-potion-effect", ClearPotionEffectEntityModule.class);
        manager.addModule("add-custom-effect", AddCustomEffectEntityModule.class);
        manager.addModule("remove-custom-effect", RemoveCustomEffectEntityModule.class);
        manager.addModule("clear-custom-effect", ClearCustomEffectEntityModule.class);
        manager.addModule("lifespan", LifespanEntityModule.class);
        manager.addModule("speed", SpeedEntityModule.class);
        manager.addModule("equipment", EquipmentEntityModule.class);
        manager.addModule("adaptive", AdaptiveEntityModule.class);
        manager.addModule("broadcast", BroadcastModule.class);
        manager.addModule("external-call", ExternalCallEntityModule.class);
        manager.addModule("burn", BurnEntityModule.class);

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
        return ModuleManager.getInstance();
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
        return WeaponManager.getInstance();
    }

    public void load() {
        // Reload config files
        Configs.load();

        // Reload all util classes
        Text.load();
        ChemistryManager.getInstance().load();
        CollectibleManager.getInstance().load();
        ArmorManager.getInstance().load();
        MobConfigManager.getInstance().load();
        BulletManager.getInstance().load();
        WeaponManager.getInstance().load();
        LootCrateManager.getInstance().load();

        Level.load();
        GameStructure.load();

        ModuleManager.getInstance().load();
    }
}
