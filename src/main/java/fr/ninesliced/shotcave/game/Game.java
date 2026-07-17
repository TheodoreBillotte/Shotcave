package fr.ninesliced.shotcave.game;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.result.InsertOneResult;
import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.event.game.*;
import fr.ninesliced.shotcave.api.game.*;
import fr.ninesliced.shotcave.api.generation.BossRoomInfo;
import fr.ninesliced.shotcave.api.generation.MazeInfo;
import fr.ninesliced.shotcave.api.generation.generator.IDungeonGenerator;
import fr.ninesliced.shotcave.api.generation.rooms.GenerationRoomType;
import fr.ninesliced.shotcave.api.generation.rooms.IRoom;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.config.PluginConfig;
import fr.ninesliced.shotcave.database.Database;
import fr.ninesliced.shotcave.database.entity.GameStats;
import fr.ninesliced.shotcave.database.entity.PlayerStats;
import fr.ninesliced.shotcave.exception.NotAGameEntityException;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.object.ShopDisplay;
import fr.ninesliced.shotcave.tool.*;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.FloatingDisplay;
import fr.ninesliced.shotcave.ui.GameScoreboard;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2d;
import org.joml.Vector2i;
import org.joml.Vector3f;
import org.joml.Vector3i;

import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Level;

public class Game implements IGame {
    protected final List<MazeInfo> generationInfos = Collections.synchronizedList(new ArrayList<>());
    protected final HashMap<UUID, IGameEntity> entities = new HashMap<>();
    protected final HashMap<UUID, IWeaponObject> weapons = new HashMap<>();
    protected final HashMap<UUID, IArmorObject> armors = new HashMap<>();
    private final List<IGameLivingEntity> boss = new ArrayList<>();
    protected final GameStructure structure;
    protected final List<IGamePlayer> players;
    protected final List<IGamePlayer> spectators;
    private ContextVariables contextVariables;
    private Location dungeonStart;
    private final Location dungeonLoc;
    protected final GameRunnable runnable;
    protected final GamePlayer host;
    private final Location dungeonSpawn;
    protected final BossBar progressBossBar;
    private final Random random;
    private final GameMath math;
    protected boolean generationDone = false;
    protected int currentLevel;
    protected volatile GameState state;
    protected int levelSpawnedMobs = 0;
    protected int remainingMobs = 0;
    protected int money;
    protected long startTimeMillis;
    private long lastCollectedMoneyTimeMillis;
    private int lastCollectedMoneyAmount;
    protected ArmorStand beginningStartTutorial;
    protected final GameScoreboard scoreboard;
    protected boolean queueStart;

    private IRoom lobbyRoom = null;

    private int generatedLevels = 0;
    private int pendingLevelCleanups = 0;
    private boolean synchronousDungeonCleanup = false;

    private final HashMap<String, List<PendingEnemy>> pendingEnemies = new HashMap<>();
    private final HashMap<String, List<PendingShopDisplay>> pendingShopDisplays = new HashMap<>();
    private final HashMap<ILevel, HashMap<Block, ILootCrate>> lootCrates;

    public Game(GameStructure structure, Player host) {
        this(structure, host, false);
    }

    public Game(GameStructure structure, Player host, boolean queueStart) {
        this.queueStart = queueStart;
        this.lootCrates = new HashMap<>();
        for (ILevel level : structure.getLevels()) {
            this.lootCrates.put(level, new HashMap<>());
        }

        this.structure = structure;
        this.scoreboard = new GameScoreboard(this);
        this.players = new ArrayList<>();
        this.spectators = new ArrayList<>();
        GamePlayer h;
        try {
            h = new GamePlayer(host, this);
        } catch (NotAGameEntityException e) {
            h = null;
            LoggerUtil.log(Level.SEVERE, "Failed to create game: " + e.getMessage());
        }
        this.host = h;
        this.state = GameState.WAITING;
        this.currentLevel = 0;
        this.runnable = new GameRunnable(this);
        this.progressBossBar = Bukkit.createBossBar("Remaining enemies", BarColor.RED, BarStyle.SEGMENTED_20);
        this.money = 0;

        ILevel startLevel = structure.getLevels().getFirst();
        this.dungeonLoc = new Location(structure.getWorld(), calculateOffset(), structure.getDungeonHeight(), 0);
        this.dungeonSpawn = dungeonLoc.clone().subtract(1, startLevel.getGenerator().getRoomHeight(), 1);
        this.random = new Random();
        this.math = new GameMath(this.random);
        spawnLobby();

        // Call the creation event
        GameCreateEvent event = new GameCreateEvent(this);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        // Register the game
        GameManager.getInstance().addGame(this);
        this.contextVariables = loadVariables();

        // Begin the scoreboard
        runnable.runTaskTimer(Shotcave.instance, 20, runnable.getDeltaTimeTicks());
    }

    public void generateLevel() {
        // Start the generation
        this.generate();

        // Game rules & options
        World world = dungeonSpawn.getWorld();
        assert world != null;
        world.setGameRule(GameRule.IMMEDIATE_RESPAWN, true);
        world.setGameRule(GameRule.ADVANCE_TIME, false);
        world.setGameRule(GameRule.MOB_GRIEFING, false);
        world.setGameRule(GameRule.SHOW_ADVANCEMENT_MESSAGES, false);
        world.setGameRule(GameRule.ADVANCE_WEATHER, false);
        world.setGameRule(GameRule.SPAWN_MOBS, false);
        world.setGameRule(GameRule.MOB_DROPS, false);
        world.setGameRule(GameRule.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0);
        world.setGameRule(GameRule.RANDOM_TICK_SPEED, 0);
    }

    private void generate() {
        Bukkit.getScheduler().runTaskAsynchronously(Shotcave.instance, () -> {
            ILevel startLevel = structure.getLevels().getFirst();
            IDungeonGenerator startGenerator = startLevel.getGenerator();
            Location dungeonSpawn = this.dungeonSpawn.clone().add(0, startGenerator.getRoomHeight(), 0);

            int i = 0;
            int startPos = 0;
            Vector3i previous = null;
            Vector offset = new Vector(0, 0, 0);
            ILevel previousLevel = null;

            for (ILevel level : structure.getLevels()) {
                if (state == GameState.ENDING)
                    break;

                IDungeonGenerator generator = level.getGenerator();
                int size = structure.getDungeonSize() / generator.getRoomSize();
                dungeonSpawn.subtract(0, generator.getRoomHeight(), 0);

                int xStartPos;
                int zStartPos;

                if (previous == null) {
                    xStartPos = (structure.getDungeonSize() / 2) / generator.getRoomSize() * generator.getRoomSize() + (generator.getRoomSize() / 2);
                    zStartPos = (structure.getDungeonSize() / 2) / generator.getRoomSize() * generator.getRoomSize() + (generator.getRoomSize() / 2);
                    previous = new Vector3i(xStartPos, dungeonSpawn.getBlockY(), zStartPos);
                } else {
                    assert previousLevel != null;
                    IDungeonGenerator previousGenerator = previousLevel.getGenerator();

                    // Calculate offset to reach the previous level exit
                    int xPosToReach = previous.x + (previousGenerator.getRoomSize() / 2) + (int) offset.getX();
                    int zPosToReach = previous.z + (previousGenerator.getRoomSize() / 2) + (int) offset.getZ();

                    xStartPos = xPosToReach / generator.getRoomSize() * generator.getRoomSize() + (generator.getRoomSize() / 2);
                    zStartPos = zPosToReach / generator.getRoomSize() * generator.getRoomSize() + (generator.getRoomSize() / 2);

                    int xOffset = xPosToReach - xStartPos;
                    int zOffset = zPosToReach - zStartPos;

                    offset.setX(xOffset);
                    offset.setZ(zOffset);
                }

                previous.y = dungeonSpawn.getBlockY();
                MazeInfo info = level.getGenerator().generate(this, i, dungeonSpawn, size, new Vector3i(xStartPos, previous.y, zStartPos), offset.clone());
                if (info == null || state == GameState.ENDING)
                    continue;

                level.setMazeInfo(info);

                if (i == 0) {
                    startPos = size / 2 * generator.getRoomSize() + 1;
                    Location barrierPos = dungeonSpawn.clone();
                    GenerationRoomType[][] maze = info.maze();
                    Vector3i entrance = info.entrance();
                    Bukkit.getScheduler().runTaskLater(Shotcave.instance, () -> {
                        if (state != GameState.ENDING)
                            level.getGenerator().spawnBarriers(maze, barrierPos, entrance.x / generator.getRoomSize(),
                                    entrance.z / generator.getRoomSize(), Material.AIR, Material.GREEN_STAINED_GLASS);
                    }, 1);
                }

                // The built-in generator registers before starting its scheduler so cleanup
                // cannot miss a room. Keep compatibility with external generators that do not.
                if (!generationInfos.contains(info))
                    generationInfos.add(info);
                previous.x = info.exit().x;
                previous.y = info.exit().y;
                previous.z = info.exit().z;
                previousLevel = level;
                i++;
            }

            dungeonStart = dungeonLoc.clone().add(startPos, 1 - startGenerator.getRoomHeight(), startPos);
            Bukkit.getScheduler().runTask(Shotcave.instance, () -> {
                if (state == GameState.ENDING)
                    return;
                Vector3f lobbyOffset = structure.getLobby().getSpawnOffset();
                beginningStartTutorial = FloatingDisplay.spawnFloatingText(
                        dungeonLoc.clone().add(lobbyOffset.x + 2, lobbyOffset.y - 1, lobbyOffset.z + 2),
                        Text.get("game.nametag-start-tutorial")
                );
                addGamePlayer(this.host);
                Player player = host.getPlayer();
                if (player == null) return;
                teleportToGameLobby(player);
                player.setGameMode(this.getStructure().getGameMode());
            });
        });
    }

    private double calculateOffset() {
        IGame farthestGame = null;
        for (IGame game : GameManager.getInstance().getGames().values()) {
            if (game == this) continue;
            if (farthestGame == null || game.getDungeonLoc().getX() > farthestGame.getDungeonLoc().getX())
                farthestGame = game;
        }
        return farthestGame == null ? 0 : farthestGame.getDungeonLoc().getX() + structure.getDungeonSize() + 100;
    }

    private ContextVariables loadVariables() {
        ContextVariables variables = new ContextVariables();
        // STATIC VARIABLES
        variables.setString("game", this.getName());
        variables.setString("game_host", this.getHost().getName());
        variables.setInt("game_max_players", () -> this.getStructure().getMaxPlayers(), null);
        variables.setInt("game_min_players", () -> this.getStructure().getMinPlayers(), null);
        variables.setInt("game_levels", () -> this.getStructure().getLevels().size(), null);

        // DYNAMIC VARIABLES
        variables.setInt("game_players", () -> this.getPlayers().size(), null);
        variables.setInt("game_level", () -> this.getCurrentLevel() + 1, null);
        variables.setString("game_level_name", () -> this.getLevel().getName(), null);
        variables.setString("game_state", () -> this.getState().name(), null);
        variables.setInt("game_money", this::getMoney, this::setMoney);
        variables.setInt("game_remaining_mobs", this::getRemainingMobs, null);
        variables.setInt("game_level_spawned_mobs", this::getLevelSpawnedMobs, null);
        variables.setInt("game_bosses", () -> this.getBosses().size(), null);
        variables.setDouble("game_bosses_health", this::getBossMaxHealthSum, null);
        variables.setDouble("game_bosses_max_health", this::getBossMaxHealthSum, null);
        variables.setDouble("game_bosses_health_percent", () -> this.getBossHealthSum() / this.getBossMaxHealthSum() * 100, null);
        variables.setLong("game_duration_ms", () -> System.currentTimeMillis() - this.getStartTimeMillis(), null);
        variables.setLong("game_duration_s", () -> (System.currentTimeMillis() - this.getStartTimeMillis()) / 1000, null);

        return variables;
    }

    public List<String> getPlayerNames() {
        ArrayList<String> playerNames = new ArrayList<>(players.size());
        for (IGamePlayer gamePlayer: players) {
            playerNames.add(gamePlayer.getName());
        }
        return playerNames;
    }

    public GameState getState() {
        return state;
    }


    @Override
    public JoinStatus getJoinStatus() {
        return switch (getState()) {
            case WAITING -> {
                if (getPlayers().size() < getStructure().getMaxPlayers()) {
                    yield JoinStatus.AVAILABLE;
                } else {
                    yield JoinStatus.FULL;
                }
            }
            case IN_GAME, ENDING -> JoinStatus.IN_GAME;
        };
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public GameStructure getStructure() {
        return structure;
    }

    public List<IGamePlayer> getPlayers() {
        return players;
    }

    public IGamePlayer getHost() {
        return host;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public boolean isGenerationDone() {
        return generationDone;
    }

    public void setGenerationDone(boolean generationDone) {
        this.generationDone = generationDone;
    }

    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = currentLevel;
    }

    public List<MazeInfo> getGenerationInfos() {
        return generationInfos;
    }

    @Override
    public MazeInfo getCurrentGenerationInfo() {
        return generationInfos.get(currentLevel);
    }

    public Location getDungeonLoc() {
        return dungeonLoc;
    }

    public Location getDungeonStart() {
        return dungeonStart;
    }

    public List<IGameEntity> getEntities() {
        return entities.values().stream().toList();
    }

    public IGameEntity getEntity(Entity entity) {
        return entities.get(entity.getUniqueId());
    }

    public IGameEntity getEntity(UUID uuid) {
        return entities.get(uuid);
    }

    public HashMap<UUID, IGameEntity> getEntitiesMap() {
        return entities;
    }

    @Override
    public IArmorObject getArmor(UUID armorId) {
        return armors.get(armorId);
    }

    @Override
    public IArmorObject getArmor(ItemStack itemStack) {
        IDataContainer dataContainer = new DataContainer(itemStack);
        UUID uuid;

        try {
            uuid = UUID.fromString(dataContainer.getString("armor_id"));
        } catch (IllegalArgumentException e) {
            return null;
        }

        return getArmor(uuid);
    }

    @Override
    public Collection<IArmorObject> getArmors() {
        return armors.values();
    }

    @Override
    public HashMap<UUID, IArmorObject> getArmorMap() {
        return armors;
    }

    @Override
    public IWeaponObject getWeapon(UUID weaponId) {
        return weapons.get(weaponId);
    }

    @Override
    public IWeaponObject getWeapon(ItemStack itemStack) {
        IDataContainer dataContainer = new DataContainer(itemStack);
        UUID uuid;

        try {
            uuid = UUID.fromString(dataContainer.getString("weapon_id"));
        } catch (IllegalArgumentException e) {
            return null;
        }

        return getWeapon(uuid);
    }

    @Override
    public Collection<IWeaponObject> getWeapons() {
        return weapons.values();
    }

    @Override
    public HashMap<UUID, IWeaponObject> getWeaponMap() {
        return weapons;
    }

    public void removeEntity(IGameEntity entity) {
        entities.remove(entity.getEntity().getUniqueId());
    }

    public Random getRandom() {
        return random;
    }

    public List<IGameLivingEntity> getBosses() {
        return boss;
    }

    public double getBossHealthSum() {
        double sum = 0.0;
        for (int i = 0; i < getBosses().size(); i++) {
            sum += getBosses().get(i).getHealth();
        }
        return sum;
    }
    public double getBossMaxHealthSum() {
        double sum = 0.0;
        for (int i = 0; i < getBosses().size(); i++) {
            sum += getBosses().get(i).getMaxHealth();
        }
        return sum;
    }

    public void addBoss(IGameLivingEntity boss) {
        this.boss.add(boss);
    }

    public void removeBoss(IGameLivingEntity boss) {
        if (boss == null || boss.getEntity() == null)
            return;
        this.boss.removeIf(b -> b != null && b.getEntity() != null && b.getEntity().getUniqueId().equals(boss.getEntity().getUniqueId()));
    }

    public int getLevelSpawnedMobs() {
        return levelSpawnedMobs;
    }

    public int getRemainingMobs() {
        return remainingMobs;
    }

    @Override
    public ILevel getLevel() {
        return structure.getLevels().get(currentLevel);
    }

    public void setLevelSpawnedMobs(int levelSpawnedMobs) {
        this.levelSpawnedMobs = levelSpawnedMobs;
    }

    public void addLevelSpawnedMobs(int amount) {
        this.levelSpawnedMobs += amount;
    }

    public void addPendingEnemy(ILevel level, PendingEnemy pendingEnemy) {
        List<PendingEnemy> pendingEnemies = this.pendingEnemies.computeIfAbsent(level.getName(), k -> new ArrayList<>());
        pendingEnemies.add(pendingEnemy);
    }

    public void addPendingShopDisplay(ILevel level, PendingShopDisplay pendingShopDisplay) {
        List<PendingShopDisplay> pendingShopDisplays = this.pendingShopDisplays.computeIfAbsent(level.getName(), k -> new ArrayList<>());
        pendingShopDisplays.add(pendingShopDisplay);
    }

    public void subLevelSpawnedMobs(int amount) {
        this.levelSpawnedMobs -= amount;
    }

    public void setRemainingMobs(int remainingMobs) {
        this.remainingMobs = remainingMobs;
    }

    public void addRemainingMobs(int amount) {
        this.remainingMobs += amount;
    }

    public void subRemainingMobs(int amount) {
        this.remainingMobs -= amount;
    }

    public void addPlayer(Player player) {
        IGamePlayer gamePlayer;
        try {
            gamePlayer = new GamePlayer(player, this);
        } catch (NotAGameEntityException e) {
            LoggerUtil.log(Level.SEVERE, "Failed to add player to game: " + e.getMessage());
            return;
        }
        GameManager.getInstance().addPlayer(gamePlayer);
        gamePlayer.init();
        player.getInventory().clear();

        players.add(gamePlayer);
    }

    public void addSpectator(Player player) {
        GamePlayer gamePlayer;
        try {
            gamePlayer = new GamePlayer(player, this);
        } catch (NotAGameEntityException e) {
            LoggerUtil.log(Level.SEVERE, "Failed to add spectator to game: " + e.getMessage());
            return;
        }
        GameManager.getInstance().addPlayer(gamePlayer);
        gamePlayer.enableGhostMode();
        player.getInventory().clear();
        gamePlayer.setState(PlayerState.SPECTATOR);
        spectators.add(gamePlayer);
    }

    protected void addGamePlayer(GamePlayer gamePlayer) {
        GameManager.getInstance().addPlayer(gamePlayer);
        gamePlayer.init();
        players.add(gamePlayer);
        getScoreboard().addPlayer(gamePlayer.getPlayer());
        if (gamePlayer.getPlayer() != null)
            gamePlayer.getPlayer().getInventory().clear();
    }

    public void addEntity(IGameEntity entity) {
        if (entity == null || entity.getEntity() == null)
            return;
        if (state == GameState.ENDING) {
            entity.getEntity().remove();
            return;
        }
        if (!(entity.getDataContainer().containsString("game") && entity.getDataContainer().getString("game").equals(getName())))
            entity.getDataContainer().setString("game", getName());
        entities.put(entity.getEntity().getUniqueId(), entity);
    }

    @Override
    public void addArmor(IArmorObject armor) {
        armors.put(armor.getObjectId(), armor);
    }

    @Override
    public void addWeapon(IWeaponObject weapon) {
        weapons.put(weapon.getObjectId(), weapon);
    }

    public void addAllEntities(List<? extends IGameEntity> entitiesList) {
        entitiesList.forEach(this::addEntity);
    }

    public BossBar getProgressBossBar() {
        return progressBossBar;
    }

    @Override
    public boolean hasPlayer(IGamePlayer gamePlayer) {
        return players.stream().anyMatch(gp -> gp.equals(gamePlayer));
    }
    @Override
    public boolean hasPlayer(Player player) {
        return players.stream().anyMatch(gp -> gp.getPlayer() != null && gp.getPlayer().getUniqueId().equals(player.getUniqueId()));
    }

    public void removePlayer(IGamePlayer gamePlayer) {
        if (gamePlayer == null || !hasPlayer(gamePlayer)) return;

        Player player = gamePlayer.getPlayer();
        if (gamePlayer.getCorpse() != null)
            gamePlayer.getCorpse().getRunnable().stop();

        if (player != null) {
            gamePlayer.disableGhostMode();
            teleportToMainLobby(player);
            player.setGlowing(false);
            this.scoreboard.resetScoreboard(player);
            this.progressBossBar.removePlayer(player);
        }

        GameManager.getInstance().removePlayer(gamePlayer);
        players.remove(gamePlayer);

        if (this.players.isEmpty() && state != GameState.ENDING)
            end(true, EndCause.QUIT);
    }

    public void removePlayer(Player player) {
        removePlayer(getGamePlayer(player));
    }

    @Override
    public void removeSpectator(Player player) {
        if (player == null) return;
        Optional<IGamePlayer> optionalGamePlayer = spectators.stream().filter(
                filter -> filter.getOfflinePlayer().getUniqueId().equals(player.getUniqueId())
        ).findFirst();
        if (optionalGamePlayer.isEmpty()) return;
        IGamePlayer gamePlayer = optionalGamePlayer.get();

        gamePlayer.disableGhostMode();
        teleportToMainLobby(player);
        player.setGlowing(false);
        this.scoreboard.resetScoreboard(player);
        this.progressBossBar.removePlayer(player);

        GameManager.getInstance().removePlayer(gamePlayer);
        spectators.remove(gamePlayer);
    }

    public void removeSpectator(IGamePlayer gamePlayer) {
        if (!spectators.contains(gamePlayer)) return;
        Player player = gamePlayer.getPlayer();
        if (player != null) {
            gamePlayer.disableGhostMode();
            teleportToMainLobby(player);
            player.setGlowing(false);
            this.scoreboard.resetScoreboard(player);
            this.progressBossBar.removePlayer(player);
        }
        GameManager.getInstance().removePlayer(gamePlayer);
        spectators.remove(gamePlayer);
    }

    public String getName() {
        return this.getHost().getName();
    }

    public void forAllTotalPlayers(Consumer<Player> consumer) {
        Consumer<IGamePlayer> finalConsumer = gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null)
                return;
            consumer.accept(player);
        };
        this.players.forEach(finalConsumer);
        this.spectators.forEach(finalConsumer);
    }

    public void forAllTotalGamePlayers(Consumer<IGamePlayer> consumer) {
        this.players.forEach(consumer);
        this.spectators.forEach(consumer);
    }

    public void teleportToLevel(Player player) {
        ILevel level = structure.getLevels().get(currentLevel);
        IDungeonGenerator generator = level.getGenerator();
        MazeInfo info = generationInfos.get(currentLevel);

        Location startPos = dungeonSpawn.clone().add(
                info.entrance().x,
                0,
                info.entrance().z
        );
        Vector offset = new Vector(info.offset().getX(), 0, info.offset().getZ());

        int highestFloorHeight = generator.getRoomHeight() - generator.getRoomHeight() / level.getFloors().size();
        startPos.add(offset).setY(info.entrance().y + highestFloorHeight);

        for (int i = highestFloorHeight; i < generator.getRoomHeight(); i++) {
            if (EntityUtil.canSpawn(EntityType.PLAYER.name(), startPos)) {
                player.teleport(startPos);
                return;
            }
            startPos.add(0, 1, 0);
        }

        player.teleport(startPos);
    }

    public IGamePlayer getGamePlayer(Player player) {
        return getGamePlayer(player.getUniqueId());
    }

    public IGamePlayer getGamePlayer(UUID uuid) {
        for (IGamePlayer gamePlayer : players) {
            if (gamePlayer.getOfflinePlayer().getUniqueId().equals(uuid))
                return gamePlayer;
        }
        return null;
    }

    public IGamePlayer getGamePlayerFromAll(Player player) {
        IGamePlayer gamePlayer = getGamePlayer(player);
        if (gamePlayer != null)
            return gamePlayer;
        for (IGamePlayer spec : spectators) {
            if (spec.getOfflinePlayer().getUniqueId().equals(player.getUniqueId()))
                return spec;
        }
        return null;
    }

    public boolean join(Player addedPlayer) {
        if (state != GameState.WAITING) {
            Text.sendMessage(addedPlayer, "game.cannot-join");
            return false;
        }

        if (players.size() >= structure.getMaxPlayers()) {
            Text.sendMessage(addedPlayer, "game.cannot-join-full");
            return false;
        }

        Text.sendMessageFormat(addedPlayer, "command.game.join-game-you", getHost().getName());
        getPlayers().forEach(gamePlayer -> {
            Player p = gamePlayer.getPlayer();
            if (p != null && p != addedPlayer)
                Text.sendMessageFormat(p, "command.game.join-game-other", addedPlayer.getName());
        });

        addPlayer(addedPlayer);
        teleportToGameLobby(addedPlayer);
        this.getScoreboard().addPlayer(addedPlayer);
        this.getProgressBossBar().addPlayer(addedPlayer);
        addedPlayer.setGameMode(this.getStructure().getGameMode());

        return true;
    }

    public void spectate(Player player) {
        addSpectator(player);
        teleportToLevel(player);
        this.getScoreboard().addPlayer(player);
        this.getProgressBossBar().addPlayer(player);
        player.setGameMode(GameMode.ADVENTURE);
    }

    @Override
    public void leave(Player player) {
        IGamePlayer quittingGamePlayer = getGamePlayerFromAll(player);
        if (quittingGamePlayer.getState() == PlayerState.SPECTATOR) {
            this.removeSpectator(player);
            return;
        }

        if (state != GameState.WAITING) {
            Text.sendMessage(player, "game.cannot-leave");
            return;
        }

        Player hostPlayer = host.getPlayer();
        if (player == hostPlayer) {
            Text.sendMessage(player, "game.cannot-leave-host");
            return;
        }

        this.removePlayer(player);

        if (hostPlayer == null)
            return;
        players.forEach(gPlayer -> {
            Player receiver = gPlayer.getPlayer();
            if (receiver == null) return;
            if (receiver.getUniqueId().equals(player.getUniqueId()))
                Text.sendMessageFormat(receiver, "command.game.leave-game-you", host.getName());
            else
                Text.sendMessageFormat(receiver, "command.game.leave-game-other", player.getName());
        });
    }

    @Override
    public void kick(Player player) {
        IGamePlayer kickedGamePlayer = getGamePlayerFromAll(player);
        if (kickedGamePlayer.getState() == PlayerState.SPECTATOR) return;

        this.removePlayer(player);

        Player hostPlayer = getHost().getPlayer();
        if (hostPlayer == null)
            return;
        players.forEach(gPlayer -> {
            Player receiver = gPlayer.getPlayer();
            if (receiver == null) return;
            if (receiver.getUniqueId().equals(player.getUniqueId()))
                Text.sendMessageFormat(receiver, "command.game.kicked-game-you", host.getName());
            else
                Text.sendMessageFormat(receiver, "command.game.kicked-game-other", player.getName());
        });
    }

    public void disband(Player player) {
        if (state != GameState.WAITING) {
            Text.sendMessage(player, "game.cannot-disband");
            return;
        }

        if (player != host.getPlayer()) {
            Text.sendMessage(player, "game.cannot-disband-host");
            return;
        }

        players.forEach(gamePlayer -> {
            Player receiver = gamePlayer.getPlayer();
            if (receiver == null) return;
            Text.sendMessage(receiver, "game.disband");
        });
        end(true, EndCause.QUIT);
    }

    public boolean start() {
        // Kick offline players
        for (int i = getPlayers().size() - 1; i >= 0; i--) {
            IGamePlayer gamePlayer = getPlayers().get(i);
            if (!gamePlayer.getOfflinePlayer().isOnline()) {
                this.removePlayer(gamePlayer);
            }
        }

        // Call the start event
        GameStartEvent event = new GameStartEvent(this);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return false;

        Player host = this.host.getPlayer();
        if (host == null) return false;
        if (!generationDone) {
            queueStart = true;
            host.sendMessage(Text.get("game.generation-not-done"));
            return false;
        }

        if (state != GameState.WAITING) {
            host.sendMessage(Text.get("game.already-started"));
            return false;
        }

        if (players.size() < structure.getMinPlayers()) {
            host.sendMessage(Text.get("game.not-enough-players"));
            return false;
        }

        this.startTimeMillis = System.currentTimeMillis();
        this.beginningStartTutorial.remove();

        setState(GameState.IN_GAME);
        ILevel level = structure.getLevels().getFirst();
        IDungeonGenerator generator = level.getGenerator();
        MazeInfo info = generationInfos.getFirst();
        level.getGenerator().spawnBarriers(info.maze(), dungeonSpawn, info.entrance().x / generator.getRoomSize(),
                info.entrance().z / generator.getRoomSize(), Material.GREEN_STAINED_GLASS, Material.AIR);
        level.getNaturalSpawn().spawnMobs(this, info, getLevelOrigin(info));
        spawnPending();
        levelSpawnedMobs = entities.size();

        // Setup players
        setupPlayers();
        return true;
    }

    protected void setupPlayers() {
        sendLevelTitle();
        this.players.forEach(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null) return;

            player.getInventory().clear();
            player.setNoDamageTicks(20);
            gamePlayer.reset();
            gamePlayer.refillHealth();

            this.structure.getEquipments().giveItems(gamePlayer);
        });

        this.forAllTotalPlayers(p -> {
            teleportToLevel(p);
            this.progressBossBar.addPlayer(p);
        });
    }

    public void restart() {
        Player host = this.host.getPlayer();
        if (host == null) return;

        List<Player> playersToAdd = players.stream().map(IGamePlayer::getPlayer).filter(Objects::nonNull).toList();
        List<Player> spectatorsToAdd = spectators.stream().map(IGamePlayer::getPlayer).filter(Objects::nonNull).toList();

        Game newGame = new Game(structure, host, true);

        end(true, EndCause.RESTART);

        newGame.generateLevel();
        newGame.sendCreationMessages(host);

        playersToAdd.forEach(newGame::addPlayer);
        spectatorsToAdd.forEach(newGame::addSpectator);
    }

    public void end(boolean instant, EndCause cause) {
        if (state == GameState.ENDING) {
            if (instant && cause == EndCause.SERVER_SHUTDOWN) {
                synchronousDungeonCleanup = true;
                exit();
            }
            return;
        }

        synchronousDungeonCleanup = cause == EndCause.SERVER_SHUTDOWN;
        state = GameState.ENDING;
        clearMobs();
        players.forEach(gamePlayer -> {
            gamePlayer.reset();
            gamePlayer.refillHealth();
            gamePlayer.reset();
            if (gamePlayer.getCorpse() != null)
                gamePlayer.getCorpse().getRunnable().stop();
        });

        try {
            if (runnable != null)
                runnable.cancel();
        } catch (IllegalStateException ignored) {}

        // Call the end event
        GameEndEvent event = new GameEndEvent(this, cause);
        Bukkit.getPluginManager().callEvent(event);

        if (instant)
            exit();
        else
            Bukkit.getScheduler().runTaskLater(Shotcave.instance, this::exit, 20 * 10);
    }

    protected void exit() {
        clearMobs();

        // this is kinda messy, refactor it?
        this.players.forEach(gamePlayer -> {
            gamePlayer.reset();
            if (gamePlayer.getCorpse() != null)
                gamePlayer.getCorpse().getRunnable().stop();
            Player player = gamePlayer.getPlayer();
            if (player == null) return;
            player.getActivePotionEffects().clear();
            player.getInventory().clear();
            player.setGlowing(false);
        });

        this.spectators.forEach(spectator -> {
            Player player = spectator.getPlayer();
            if (player == null) return;

            spectator.disableGhostMode();
            GameManager.getInstance().removePlayer(spectator);
        });

        this.forAllTotalPlayers(player -> {
            teleportToMainLobby(player);
            this.scoreboard.resetScoreboard(player);
        });

        this.progressBossBar.removeAll();

        if (PluginConfig.getConfig().clearDungeonOnEnd()) {
            for (IGamePlayer gamePlayer : players)
                GameManager.getInstance().removePlayer(gamePlayer);
            for (IGamePlayer gamePlayer : spectators)
                GameManager.getInstance().removePlayer(gamePlayer);
            players.clear();
            spectators.clear();
            clearDungeon();
        } else {
            GameManager.getInstance().removeGame(this);
        }
    }

    private void clearDungeon() {
        ILevel firstLevel = structure.getLevels().getFirst();
        firstLevel.getGenerator().cleanRoom(lobbyRoom, dungeonLoc, new Vector2i());

        int levelsToClean = Math.min(structure.getLevels().size(), generationInfos.size());
        if (synchronousDungeonCleanup) {
            for (int i = 0; i < levelsToClean; i++)
                cleanLevelNow(structure.getLevels().get(i), generationInfos.get(i));
            GameManager.getInstance().removeGame(this);
            return;
        }

        pendingLevelCleanups = levelsToClean;
        if (pendingLevelCleanups == 0) {
            GameManager.getInstance().removeGame(this);
            return;
        }

        for (int i = 0; i < levelsToClean; i++) {
            ILevel level = structure.getLevels().get(i);
            MazeInfo info = generationInfos.get(i);
            level.getGenerator().clean(this, getLevelOrigin(info), new Vector(), info.maze());
        }
    }

    private void cleanLevelNow(ILevel level, MazeInfo info) {
        IDungeonGenerator generator = level.getGenerator();
        Location levelOrigin = getLevelOrigin(info);
        GenerationRoomType[][] maze = info.maze();
        for (int z = 0; z < maze.length; z++) {
            for (int x = 0; x < maze[z].length; x++) {
                if (maze[z][x] != GenerationRoomType.VOID)
                    generator.cleanRoom(null, levelOrigin, new Vector2i(x, z));
            }
        }
    }

    public void levelGenerated() {
        if (state == GameState.ENDING)
            return;
        this.generatedLevels++;
        if (generatedLevels == structure.getLevels().size()) {
            this.broadcast(Text.get("game.level-generated"));
            this.generationDone = true;
            if (this.isQueueStart())
                this.start();
        }
    }

    public void levelCleaned() {
        if (pendingLevelCleanups <= 0)
            return;
        pendingLevelCleanups--;
        if (pendingLevelCleanups == 0)
            GameManager.getInstance().removeGame(this);
    }

    public void victory() {
        progressBossBar.setTitle(Text.get("game.bossbar.won"));
        progressBossBar.setColor(BarColor.GREEN);
        progressBossBar.setProgress(1);

        sendTitle(Text.get("game.victory.title"), Text.get("game.victory.subtitle"), 10, 70, 20);
        end(false, EndCause.WIN);
    }

    public void fail() {
        sendTitle(Text.get("game.failure.title"), Text.get("game.failure.subtitle"), 10, 70, 20);
        broadcast(Text.get("game.failure.broadcast"));
        end(false, EndCause.DEFEAT);
    }

    public void stop() {
        this.stop(false);
    }
    public void stop(boolean instant) {
        sendTitle(Text.get("game.stop.title"), Text.get("game.stop.subtitle"), 10, 70, 20);
        broadcast(Text.get("game.stop.broadcast"));
        end(instant, EndCause.STOP);
    }

    public void levelCleared() {
        ILevel level = structure.getLevels().get(currentLevel);
        IDungeonGenerator generator = level.getGenerator();
        MazeInfo info = generationInfos.get(currentLevel);
        Location endPos = dungeonSpawn.clone().add(info.exit().x, 0, info.exit().z);
        endPos.setY(info.exit().y + 1);

        progressBossBar.setTitle(Text.get("game.bossbar.boss-killed"));
        progressBossBar.setProgress(1);

        changeBossRoom(true);
        this.broadcast(Text.get("game.broadcast.dungeon-cleared"));

        players.forEach(p -> {
            Player player = p.getPlayer();
            if (player == null) return;
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 10f, 1.7f);
        });

        // remove the 4 center room blocks
        endPos.add(generator.getRoomSize() / 2D, -1, generator.getRoomSize() / 2D);
        endPos.add(info.offset());
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                endPos.clone().subtract(x, 0, z).getBlock().setType(Material.AIR);
                endPos.clone().subtract(x, 1, z).getBlock().setType(Material.AIR);
            }
        }

        // Call the level cleared event
        GameLevelClearedEvent event = new GameLevelClearedEvent(this);
        Bukkit.getPluginManager().callEvent(event);
    }

    public boolean isPlayerInsideBossRoom() {
        Recti bossRoom = this.getBossActivationBounds();

        for (IGamePlayer gamePlayer : getAlivePlayers()) {
            Player player = gamePlayer.getPlayer();
            if (player == null) continue;
            if (bossRoom.containsInclusive(player.getLocation().getBlockX(), player.getLocation().getBlockZ()))
                return true;
        }
        return false;
    }

    @Override
    public Recti getBossActivationBounds() {
        IDungeonGenerator generator = getLevel().getGenerator();
        MazeInfo info = getCurrentGenerationInfo();
        BossRoomInfo bossRoomInfo = info.bossRoomInfo();

        Location levelPosition = getLevelOrigin(info);
        return new Recti(
                levelPosition.getBlockX() + bossRoomInfo.pos().x * generator.getRoomSize() + generator.getBossEntryOffset(),
                levelPosition.getBlockZ() + bossRoomInfo.pos().y * generator.getRoomSize() + generator.getBossEntryOffset(),
                generator.getBossRoomSize() * generator.getRoomSize() - generator.getBossEntryOffset() * 2,
                generator.getBossRoomSize() * generator.getRoomSize() - generator.getBossEntryOffset() * 2
        );
    }

    @Override
    public Cuboidi getBossRoomBounds() {
        IDungeonGenerator generator = getLevel().getGenerator();
        MazeInfo info = getCurrentGenerationInfo();
        BossRoomInfo bossRoomInfo = info.bossRoomInfo();

        Location levelPosition = getLevelOrigin(info);

        Vector3i a = new Vector3i(
                levelPosition.getBlockX() + bossRoomInfo.pos().x * generator.getRoomSize(),
                info.entrance().y,
                levelPosition.getBlockZ() + bossRoomInfo.pos().y * generator.getRoomSize()
        );

        Vector3i b = new Vector3i(
                a.x + generator.getBossRoomSize() * generator.getRoomSize(),
                a.y + this.getLevel().getGenerator().getRoomHeight(),
                a.z + generator.getBossRoomSize() * generator.getRoomSize()
        );

        return new Cuboidi(a, b);
    }

    public void changeBossRoom(boolean open) {
        MazeInfo info = generationInfos.get(currentLevel);
        getLevel().getGenerator().spawnBossRoom(this, info.bossRoomInfo(), getLevelOrigin(info), open);
    }

    public Location getBossRoomEntryLocation() {
        IDungeonGenerator generator = getLevel().getGenerator();
        MazeInfo info = generationInfos.get(currentLevel);
        BossRoomInfo bossRoomInfo = info.bossRoomInfo();

        Location levelPosition = getLevelOrigin(info).add(0, 2, 0);

        Vector2d offset = getPlayerOffsetInBossRoom(generator, bossRoomInfo);

        Location loc = levelPosition.clone().add(
                bossRoomInfo.pos().x * generator.getRoomSize() + offset.x,
                0,
                bossRoomInfo.pos().y * generator.getRoomSize() + offset.y
        );

        loc.setYaw(((bossRoomInfo.rotation() + 2) % 4) * 90F);
        return loc;
    }

    @NotNull
    private static Vector2d getPlayerOffsetInBossRoom(IDungeonGenerator generator, BossRoomInfo bossRoomInfo) {
        double roomSize = generator.getRoomSize() * generator.getBossRoomSize();
        int bossRoomOffset = generator.getBossEntryOffset();

        return switch (bossRoomInfo.rotation()) {
            case 0 -> new Vector2d(roomSize / 2D, roomSize - bossRoomOffset);
            case 1 -> new Vector2d(-roomSize + bossRoomOffset, roomSize / 2D);
            case 2 -> new Vector2d(roomSize / 2D, bossRoomOffset);
            case 3 -> new Vector2d(roomSize - bossRoomOffset, roomSize / 2D);
            default -> throw new IllegalStateException("Unexpected value: " + bossRoomInfo.rotation());
        };
    }

    public void spawnBoss() {
        ILevel level = structure.getLevels().get(currentLevel);
        IDungeonGenerator generator = level.getGenerator();
        MazeInfo info = generationInfos.get(currentLevel);

        changeBossRoom(false);

        Location endPos = getLevelOrigin(info).add(
                info.exit().x + generator.getRoomSize() / 2D,
                0,
                info.exit().z + generator.getRoomSize() / 2D);
//        broadcast(Text.format("game.boss.spawn", level.getBosses().get(0).getName()));
        players.forEach(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null) return;
            player.playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 1.0f, 1.0f);
            player.teleport(getBossRoomEntryLocation());
        });

        Location bossSpawnLoc = endPos.clone().add(0, 1, 0);

        level.getBosses().forEach(mobConfig -> mobConfig.spawn(bossSpawnLoc, this, true, null));
    }

    public void addAllPassengersAsBosses(IGameEntity gameEntity) {
        if (!(gameEntity instanceof IGameLivingEntity livingEntity))
            return;

        addBoss(livingEntity);
        for (Entity passenger: gameEntity.getEntity().getPassengers()) {
            IGameEntity gamePassenger = GameManager.getInstance().getGameEntity(passenger);
            addAllPassengersAsBosses(gamePassenger);
        }
    }

    public void nextLevel() {
        this.remainingMobs = 0;
        this.levelSpawnedMobs = 0;
        if (currentLevel + 1 >= structure.getLevels().size()) {
            victory();
            return;
        }

        ILevel level = structure.getLevels().get(currentLevel + 1);

        // Clear mobs from the previous level
        clearMobs();

        // Spawn mobs for the next level
        MazeInfo info = generationInfos.get(currentLevel + 1);
        Location levelOrigin = getLevelOrigin(info);
        level.getNaturalSpawn().spawnMobs(this, info, levelOrigin);
        currentLevel++;
        spawnPending();

        // Teleport players to the next level
        players.forEach(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null) return;
            if (gamePlayer.getState() == PlayerState.DEAD) {
                gamePlayer.revive(null, levelOrigin);
                gamePlayer.refillHealth();
                structure.getEquipments().giveItems(gamePlayer);
            } else if (gamePlayer.getState() == PlayerState.FAINTED || gamePlayer.getState() == PlayerState.REVIVING) {
                gamePlayer.revive(null, levelOrigin);
            }
        });
        sendLevelTitle();

        this.forAllTotalPlayers(this::teleportToLevel);

        // Call the next level event
        GameNextLevelEvent event = new GameNextLevelEvent(this);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public void registerLootCrate(ILootCrate lootCrate, Block block, ILevel level) {
        this.lootCrates.get(level).put(block, lootCrate);
    }

    @Nullable
    @Override
    public ILootCrate getLootCrate(Block block) {
        return this.lootCrates.get(getLevel()).get(block);
    }

    @Override
    public void removeLootCrate(Block block) {
        this.lootCrates.get(getLevel()).remove(block);
    }

    private void spawnPending() {
        ILevel level = structure.getLevels().get(currentLevel);
        List<PendingEnemy> pendingEnemies = this.pendingEnemies.get(level.getName());
        List<PendingShopDisplay> pendingShopDisplays = this.pendingShopDisplays.get(level.getName());

        if (pendingEnemies != null) {
            pendingEnemies.forEach(pendingEnemy -> addEntity(pendingEnemy.enemy().spawn(pendingEnemy.location(), this)));
            pendingEnemies.clear();
        }

        if (pendingShopDisplays != null) {
            pendingShopDisplays.forEach(pendingShopDisplay ->
                    addEntity(ShopDisplay.spawn(this, pendingShopDisplay.location(), pendingShopDisplay.lootTable(), pendingShopDisplay.price())));
            pendingShopDisplays.clear();
        }
    }

    public boolean isInBounds(Location location) {
        ILevel level = structure.getLevels().get(currentLevel);
        IDungeonGenerator generator = level.getGenerator();
        MazeInfo info = generationInfos.get(currentLevel);
        Location levelPosition = getLevelOrigin(info);

        int roomSize = generator.getRoomSize();
        GenerationRoomType[][] maze = info.maze();

        int x = Math.floorDiv(location.getBlockX() - levelPosition.getBlockX(), roomSize);
        int z = Math.floorDiv(location.getBlockZ() - levelPosition.getBlockZ(), roomSize);

        return x >= 0 && x < maze.length && z >= 0 && z < maze.length && maze[z][x] != GenerationRoomType.VOID;
    }

    public void clearMobs() {
        new ArrayList<>(getEntities()).forEach(e -> {
            if (e != null)
                e.remove();
        });
        entities.clear();

        boss.forEach(b -> {
            if (b.getEntity() != null)
                b.getEntity().remove();
        });
        boss.clear();

        World world = structure.getWorld();
        for (Entity entity : new ArrayList<>(world.getEntities())) {
            if (entity instanceof Player)
                continue;
            DataContainer data = new DataContainer(entity);
            if (getName().equals(data.getString("game")))
                entity.remove();
        }

        remainingMobs = 0;
    }

    protected void spawnLobby() {
        Lobby lobby = structure.getLobby();
        this.lobbyRoom = lobby.getRandomRoom();
        structure.getLevels().getFirst().getGenerator().spawnRoom(this, lobbyRoom, 0, dungeonLoc, 0, 0);
    }

    private Location getLevelOrigin(MazeInfo info) {
        Location levelOrigin = dungeonSpawn.clone().add(info.offset());
        levelOrigin.setY(info.entrance().y);
        return levelOrigin;
    }

    @Override
    public void teleportToMainLobby(Player player) {
        player.teleport(PluginConfig.getConfig().getLobby());
    }

    @Override
    public void teleportToGameLobby(Player player) {
        Vector3f offset = structure.getLobby().getSpawnOffset();
        player.teleport(dungeonLoc.clone().add(offset.x, offset.y, offset.z));
    }

    @Override
    public void broadcast(String message) {
        Consumer<IGamePlayer> consumer = gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null) return;
            player.sendMessage(message);
        };
        players.forEach(consumer);
        spectators.forEach(consumer);
    }

    @Override
    public void sendTitle(String title, String subtitle) {
        sendTitle(title, subtitle, 10, 20 * 5, 20);
    }

    @Override
    public void sendTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        this.forAllTotalPlayers(player -> player.sendTitle(title, subtitle, fadeIn, stay, fadeOut));
    }

    protected void sendLevelTitle() {
        ILevel level = structure.getLevels().get(currentLevel);
        sendTitle("§l§6" + Text.format("game.level-title", level.getWorldLevelName()), "§7" + level.getWorldName());
    }

    @Override
    public List<IGamePlayer> getAlivePlayers() {
        return players.stream().filter(gamePlayer -> gamePlayer.getState() == PlayerState.ALIVE).toList();
    }

    @Override
    public void addMoney(int amount) {
        this.money += amount;
        this.lastCollectedMoneyAmount = amount;
        this.lastCollectedMoneyTimeMillis = System.currentTimeMillis();
    }

    public void subMoney(int amount) {
        this.money -= amount;
    }
    public void setMoney(int amount) {
        this.money = amount;
    }
    public int getMoney() {
        return this.money;
    }

    public int getLastCollectedMoneyAmount() {
        return lastCollectedMoneyAmount;
    }

    public long getLastCollectedMoneyTimeMillis() {
        return lastCollectedMoneyTimeMillis;
    }

    public ArmorStand getBeginningStartTutorial() {
        return beginningStartTutorial;
    }

    public GameScoreboard getScoreboard() {
        return scoreboard;
    }

    public Location getDungeonSpawn() {
        return dungeonSpawn;
    }

    @Override
    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    @Override
    public boolean isQueueStart() {
        return queueStart;
    }

    @Override
    public List<IGamePlayer> getSpectators() {
        return spectators;
    }

    @Override
    public HashMap<ILevel, HashMap<Block, ILootCrate>> getLootCrates() {
        return lootCrates;
    }

    @Override
    public HashMap<Block, ILootCrate> getLootCrates(int level) {
        return lootCrates.get(structure.getLevels().get(level));
    }

    @Override
    public boolean isLootCrate(Block clickedBlock, ILevel level) {
        return this.getLootCrates().get(level).containsKey(clickedBlock);
    }

    @Override
    public void sendCreationMessages(Player player) {
        player.sendMessage(Text.get("command.game.created-confirm"));
        player.sendMessage(Text.format("command.game.created-join", player.getName()));
        player.sendMessage(Text.get("command.game.generating"));
    }

    @Override
    public void sendMessage(String message) {
        this.forAllTotalPlayers(player -> player.sendMessage(message));
    }

    @Override
    public ContextVariables getContextVariables() {
        return contextVariables;
    }

    public GameMath getMath() {
        return math;
    }
}
