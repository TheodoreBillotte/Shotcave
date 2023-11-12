package fr.theobosse.shotcave.game;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.event.game.*;
import fr.theobosse.shotcave.api.game.*;
import fr.theobosse.shotcave.api.generation.BossRoomInfo;
import fr.theobosse.shotcave.api.generation.MazeInfo;
import fr.theobosse.shotcave.api.generation.generator.IDungeonGenerator;
import fr.theobosse.shotcave.api.generation.rooms.GenerationRoomType;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.objects.ShopDisplay;
import fr.theobosse.shotcave.objects.weapons.bullet.RaycastTravellingBullet;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.tools.EntityUtil;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.tools.Recti;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import fr.theobosse.shotcave.ui.GameScoreboardManager;
import org.bukkit.*;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.joml.Vector2d;
import org.joml.Vector3i;

import java.util.*;
import java.util.logging.Level;

public class Game implements IGame {

    protected final List<MazeInfo> generationInfos = new ArrayList<>();
    protected final List<Entity> entities = new ArrayList<>();
    private final List<IGameLivingEntity> boss = new ArrayList<>();
    protected final GameStructure structure;
    protected final List<IGamePlayer> players;
    private Location dungeonStart;
    private final Location dungeonLoc;
    protected final GameRunnable runnable;
    protected final GamePlayer host;
    private final Location dungeonSpawn;
    protected final BossBar progressBossBar;
    private final Random random;
    protected boolean generationDone = false;
    protected int currentLevel;
    protected GameState state;
    protected int levelSpawnedMobs = 0;
    protected int remainingMobs = 0;
    protected int money;
    protected long startTimeMillis;
    private long lastCollectedMoneyTimeMillis;
    private int lastCollectedMoneyAmount;
    protected ArmorStand beginningStartTutorial;
    protected final GameScoreboardManager scoreboardManager;
    protected boolean queueStart;

    private final HashMap<String, List<PendingEnemy>> pendingEnemies = new HashMap<>();
    private final HashMap<String, List<PendingShopDisplay>> pendingShopDisplays = new HashMap<>();

    public Game(GameStructure structure, Player host) {
        this(structure, host, false);
    }

    public Game(GameStructure structure, Player host, boolean queueStart) {
        this.queueStart = queueStart;

        this.structure = structure;
        this.scoreboardManager = new GameScoreboardManager(this);
        this.players = new ArrayList<>();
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

        ILevel startLevel = structure.getLevels().get(0);
        this.dungeonLoc = new Location(structure.getWorld(), calculateOffset(), structure.getDungeonHeight(), 0);
        this.dungeonSpawn = dungeonLoc.clone().subtract(1, startLevel.getGenerator().getRoomHeight(), 1);
        this.random = new Random();

        // Call the creation event
        GameCreateEvent event = new GameCreateEvent(this);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        // Register the game
        GameManager.addGame(this);
    }

    public void generateLevel() {
        // Start the generation
        this.generate();

        // Game rules & options
        World world = dungeonSpawn.getWorld();
        assert world != null;
        world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        world.setGameRule(GameRule.MOB_GRIEFING, false);
        world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
        world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
        world.setGameRule(GameRule.DO_MOB_LOOT, false);
        world.setGameRule(GameRule.DO_FIRE_TICK, false);
        world.setGameRule(GameRule.RANDOM_TICK_SPEED, 0);
    }

    private void generate() {
        Bukkit.getScheduler().runTaskAsynchronously(Shotcave.instance, () -> {
            ILevel startLevel = structure.getLevels().get(0);
            IDungeonGenerator startGenerator = startLevel.getGenerator();
            Location dungeonSpawn = this.dungeonSpawn.clone().add(0, startGenerator.getRoomHeight(), 0);

            int i = 0;
            int startPos = 0;
            Vector3i previous = null;
            Vector offset = new Vector(0, 0, 0);
            ILevel previousLevel = null;

            for (ILevel level : structure.getLevels()) {
                IDungeonGenerator generator = level.getGenerator();
                int size = structure.getDungeonSize() / startGenerator.getRoomSize();
                dungeonSpawn.subtract(0, generator.getRoomHeight(), 0);
                if (previous == null)
                    previous = new Vector3i(structure.getDungeonSize() / 2, dungeonSpawn.getBlockY(), structure.getDungeonSize() / 2);

                if (previousLevel != null) {
                    IDungeonGenerator previousGenerator = previousLevel.getGenerator();

                    // Calculate offset to reach the previous level exit
                    int xPosToReach = previous.x + (previousGenerator.getRoomSize() / 2);
                    int zPosToReach = previous.z + (previousGenerator.getRoomSize() / 2);
                    int xOffset = xPosToReach - (xPosToReach / generator.getRoomSize() * generator.getRoomSize() + (generator.getRoomSize() / 2) + (int) offset.getX());
                    int zOffset = zPosToReach - (zPosToReach / generator.getRoomSize() * generator.getRoomSize() + (generator.getRoomSize() / 2) + (int) offset.getZ());
                    offset.setX(xOffset);
                    offset.setZ(zOffset);
                }

                previous.y = dungeonSpawn.getBlockY();
                MazeInfo info = level.getGenerator().generate(this, i, dungeonSpawn, size, cloneVector(previous), offset.clone());
                if (info == null)
                    continue;

                if (i == 0) {
                    startPos = size / 2 * generator.getRoomSize() + 1;
                    Location barrierPos = dungeonSpawn.clone();
                    GenerationRoomType[][] maze = info.maze();
                    Vector3i entrance = info.entrance();
                    Bukkit.getScheduler().runTaskLater(Shotcave.instance, () ->
                            level.getGenerator().spawnBarriers(maze, barrierPos, entrance.x / generator.getRoomSize(),
                                    entrance.z / generator.getRoomSize(), Material.AIR, Material.GREEN_STAINED_GLASS), 1);
                }

                generationInfos.add(info);
                previous.x = info.exit().x;
                previous.y = info.exit().y;
                previous.z = info.exit().z;
                previousLevel = level;
                i++;
            }

            dungeonStart = dungeonLoc.clone().add(startPos, 1 - startGenerator.getRoomHeight(), startPos);
            Bukkit.getScheduler().runTask(Shotcave.instance, () -> {
                beginningStartTutorial = DisplayText.spawnFloatingText(this.dungeonStart.clone().add(2, -1, 2), Text.get("game.nametag-start-tutorial"));
                addGamePlayer(this.host);
                Player player = host.getPlayer();
                if (player == null) return;
                teleportToLevel(player);
                player.setGameMode(GameMode.ADVENTURE);
            });
        });
    }

    private double calculateOffset() {
        IGame farthestGame = null;
        for (IGame game : GameManager.getGames().values()) {
            if (game == this) continue;
            if (farthestGame == null || game.getDungeonLoc().getX() > farthestGame.getDungeonLoc().getX())
                farthestGame = game;
        }
        return farthestGame == null ? 0 : farthestGame.getDungeonLoc().getX() + structure.getDungeonSize() + 100;
    }

    public List<String> getPlayerNames() {
        ArrayList<String> playerNames = new ArrayList<>(players.size());
        for (IGamePlayer gamePlayer: players) {
            playerNames.add(gamePlayer.getName());
        }
        return playerNames;
    }

    private Vector3i cloneVector(Vector3i vector) {
        return new Vector3i(vector.x, vector.y, vector.z);
    }

    public GameState getState() {
        return state;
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

    public Location getDungeonLoc() {
        return dungeonLoc;
    }

    public Location getDungeonStart() {
        return dungeonStart;
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public Random getRandom() {
        return random;
    }

    public List<IGameLivingEntity> getBoss() {
        return boss;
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
        GamePlayer gamePlayer;
        try {
            gamePlayer = new GamePlayer(player, this);
        } catch (NotAGameEntityException e) {
            LoggerUtil.log(Level.SEVERE, "Failed to add player to game: " + e.getMessage());
            return;
        }
        GameManager.addPlayer(gamePlayer);
        gamePlayer.reset();
        player.getInventory().clear();
        players.add(gamePlayer);
    }

    protected void addGamePlayer(GamePlayer gamePlayer) {
        GameManager.addPlayer(gamePlayer);
        gamePlayer.reset();
        players.add(gamePlayer);
        if (gamePlayer.getPlayer() != null)
            gamePlayer.getPlayer().getInventory().clear();
    }

    public void addEntity(Entity entity) {
        entities.add(entity);
    }

    public BossBar getProgressBossBar() {
        return progressBossBar;
    }

    public void removePlayer(Player player) {
        Optional<IGamePlayer> optionalGamePlayer = players.stream().filter(filter -> filter.getOfflinePlayer().getUniqueId().equals(player.getUniqueId())).findFirst();
        if (optionalGamePlayer.isEmpty()) return;
        IGamePlayer gamePlayer = optionalGamePlayer.get();
        GameManager.removePlayer(gamePlayer);
        players.remove(gamePlayer);

    }

    public String getName() {
        return this.getHost().getName();
    }

    public void teleportToLevel(Player player) {
        ILevel level = structure.getLevels().get(currentLevel);
        IDungeonGenerator generator = level.getGenerator();
        MazeInfo info = generationInfos.get(currentLevel);
        Location startPos = dungeonSpawn.clone().add(
                info.entrance().x + (double) (generator.getRoomSize() / 2),
                0,
                info.entrance().z + (double) (generator.getRoomSize() / 2)
        );
        Vector offset = new Vector(info.offset().getX(), 0, info.offset().getZ());

        int highestFloorHeight = generator.getRoomHeight() - generator.getRoomHeight() / level.getFloors().size();
        startPos.subtract(offset).setY(info.entrance().y + highestFloorHeight);
        System.out.println("OFFSET: X: " + offset.getX() + ", Z: " + offset.getZ());
        for (int i = highestFloorHeight; i < generator.getRoomHeight(); i++) {
            if (EntityUtil.canSpawn(EntityType.PLAYER, startPos)) {
                player.teleport(startPos);
                return;
            }
            startPos.add(0, 1, 0);
        }

        player.teleport(startPos);
    }

    public IGamePlayer getGamePlayer(Player player) {
        for (IGamePlayer gamePlayer : players) {
            if (gamePlayer.getOfflinePlayer().getUniqueId().equals(player.getUniqueId()))
                return gamePlayer;
        }
        return null;
    }

    public void join(Player player) {
        addPlayer(player);
        teleportToLevel(player);
        player.setGameMode(GameMode.ADVENTURE);
    }

    public void leave(Player player) {
        if (state != GameState.WAITING) {
            Text.sendMessage(player, "game.cannot-leave");
            return;
        }

        if (player == host.getPlayer()) {
            Text.sendMessage(player, "game.cannot-leave-host");
            return;
        }

        removePlayer(player);
        player.teleport(structure.getLobby());

        Player hostPlayer = getHost().getPlayer();
        players.forEach(gamePlayer -> {
            if (gamePlayer.getPlayer() == null) return;
            Player receiver = gamePlayer.getPlayer().getPlayer();
            if (receiver == null) return;
            if (hostPlayer != null)
                if (gamePlayer.getPlayer().getUniqueId().equals(player.getUniqueId()))
                    Text.sendMessageFormat(receiver, "command.game.leave-game-you", host.getName());
                else
                    Text.sendMessageFormat(receiver, "command.game.leave-game-other", player.getName());
        });

        if (players.isEmpty())
            GameManager.removeGame(this);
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
            receiver.teleport(structure.getLobby());
        });
        GameManager.removeGame(this);
    }

    public void start() {
        // Call the start event
        GameStartEvent event = new GameStartEvent(this);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        Player host = this.host.getPlayer();
        if (host == null) return;
        if (!generationDone) {
            queueStart = true;
            host.sendMessage(Text.get("game.generation-not-done"));
            return;
        }

        if (state != GameState.WAITING) {
            host.sendMessage(Text.get("game.already-started"));
            return;
        }

        this.startTimeMillis = System.currentTimeMillis();
        this.beginningStartTutorial.remove();

        setState(GameState.IN_GAME);
        ILevel level = structure.getLevels().get(0);
        IDungeonGenerator generator = level.getGenerator();
        MazeInfo info = generationInfos.get(0);
        level.getGenerator().spawnBarriers(info.maze(), dungeonSpawn, info.entrance().x / generator.getRoomSize(),
                info.entrance().z / generator.getRoomSize(), Material.GREEN_STAINED_GLASS, Material.AIR);
        level.getNaturalSpawn().spawnMobs(this, info, dungeonLoc.clone().subtract(0, generator.getRoomHeight(), 0));
        spawnPending();
        levelSpawnedMobs = entities.size();

        // Setup players
        setupPlayers();
        runnable.runTaskTimer(Shotcave.instance, 20, runnable.getDeltaTimeTicks());
    }

    protected void setupPlayers() {
        sendLevelTitle();
        players.forEach(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null) return;

            teleportToLevel(player);
            player.getInventory().clear();
            gamePlayer.reset();
            gamePlayer.refillHealth();
            this.scoreboardManager.addPlayer(player);

            this.progressBossBar.addPlayer(player);
            this.structure.getEquipments().giveItems(player);
        });
    }

    public void restart() {
        end(true, EndCause.RESTART);
        generate();

        this.levelSpawnedMobs = 0;
        this.remainingMobs = 0;
        this.queueStart = false;
        this.generationDone = false;
        this.money = 0;
        this.currentLevel = 0;
        this.state = GameState.WAITING;
    }

    public void end(boolean instant, EndCause cause) {
        clearMobs();
        players.forEach(gamePlayer -> {
            gamePlayer.reset();
            gamePlayer.refillHealth();
            if (gamePlayer.getCorpse() != null)
                gamePlayer.getCorpse().getRunnable().stop();
        });

        if (runnable != null && !runnable.isCancelled() && state == GameState.IN_GAME)
            runnable.cancel();
        state = GameState.ENDING;

        // Call the end event
        GameEndEvent event = new GameEndEvent(this, cause);
        Bukkit.getPluginManager().callEvent(event);

        if (instant)
            exit();
        else
            Bukkit.getScheduler().runTaskLater(Shotcave.instance, this::exit, 20 * 10);
    }

    protected void exit() {
        players.forEach(gamePlayer -> {
            gamePlayer.reset();
            if (gamePlayer.getCorpse() != null)
                gamePlayer.getCorpse().getRunnable().stop();
            Player player = gamePlayer.getPlayer();
            if (player == null) return;
            player.teleport(structure.getLobby());
            player.setGlowing(false);
            player.getActivePotionEffects().clear();
            player.getInventory().clear();
            GameManager.removePlayer(gamePlayer);
            this.scoreboardManager.resetScoreboard(player);
        });
        this.progressBossBar.removeAll();
        GameManager.removeGame(this);
    }

    public void victory() {
        progressBossBar.setTitle(Text.get("game.bossbar-won"));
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

        progressBossBar.setTitle(Text.get("game.bossbar-boss-killed"));
        progressBossBar.setProgress(1);

        changeBossRoom(true);
        this.broadcast(Text.get("game.dungeon-cleared-chat"));

        players.forEach(p -> {
            Player player = p.getPlayer();
            if (player == null) return;
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 10f, 1.7f);
        });

        // remove the 4 center room blocks
        endPos.add(generator.getRoomSize() / 2D, -1, generator.getRoomSize() / 2D);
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
        IDungeonGenerator generator = getLevel().getGenerator();
        MazeInfo info = generationInfos.get(currentLevel);
        BossRoomInfo bossRoomInfo = info.bossRoomInfo();

        Location levelPosition = dungeonSpawn.clone();
        levelPosition.setY(info.entrance().y);

        Recti bossRoom = new Recti(
                levelPosition.getBlockX() + bossRoomInfo.pos().x * generator.getRoomSize() + generator.getBossEntryOffset(),
                levelPosition.getBlockZ() + bossRoomInfo.pos().y * generator.getRoomSize() + generator.getBossEntryOffset(),
                generator.getBossRoomSize() * generator.getRoomSize() - generator.getBossEntryOffset() * 2,
                generator.getBossRoomSize() * generator.getRoomSize() - generator.getBossEntryOffset() * 2
        );

        for (IGamePlayer gamePlayer : players) {
            Player player = gamePlayer.getPlayer();
            if (player == null) continue;
            if (bossRoom.isPointIn(player.getLocation().getBlockX(), player.getLocation().getBlockZ()))
                return true;
        }
        return false;
    }

    public void changeBossRoom(boolean open) {
        MazeInfo info = generationInfos.get(currentLevel);
        Location levelPosition = dungeonSpawn.clone();
        levelPosition.setY(info.entrance().y);

        getLevel().getGenerator().spawnBossRoom(this, info.bossRoomInfo(), levelPosition, open);
    }

    public Location getBossRoomEntryLocation() {
        IDungeonGenerator generator = getLevel().getGenerator();
        MazeInfo info = generationInfos.get(currentLevel);
        BossRoomInfo bossRoomInfo = info.bossRoomInfo();

        Location levelPosition = dungeonSpawn.clone();
        levelPosition.setY(info.entrance().y + 2);

        double roomSize = generator.getRoomSize() * generator.getBossRoomSize();
        int bossRoomOffset = generator.getBossEntryOffset();

        Vector2d offset = switch (bossRoomInfo.rotation()) {
            case 0 -> new Vector2d(roomSize / 2D, roomSize - bossRoomOffset);
            case 1 -> new Vector2d(-bossRoomOffset, roomSize / 2D);
            case 2 -> new Vector2d(roomSize / 2D, bossRoomOffset);
            default -> new Vector2d(roomSize - bossRoomOffset, roomSize / 2D);
        };

        Location loc = levelPosition.clone().add(
                bossRoomInfo.pos().x * generator.getRoomSize() + offset.x,
                0,
                bossRoomInfo.pos().y * generator.getRoomSize() + offset.y
        );

        loc.setYaw(((bossRoomInfo.rotation() + 2) % 4) * 90F);
        return loc;
    }

    public void spawnBoss() {
        ILevel level = structure.getLevels().get(currentLevel);
        IDungeonGenerator generator = level.getGenerator();
        MazeInfo info = generationInfos.get(currentLevel);

        changeBossRoom(false);

        Location endPos = dungeonLoc.clone().add(
                info.exit().x - 1 + generator.getRoomSize() / 2D,
                0,
                info.exit().z - 1 + generator.getRoomSize() / 2D);
        endPos.setY(info.exit().y);
        broadcast(Text.format("game.boss.spawn", level.getBoss().get(0).getName()));
        players.forEach(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null) return;
            player.playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 1.0f, 1.0f);
            player.teleport(getBossRoomEntryLocation());
        });

        Location bossSpawnLoc = endPos.clone().add(0, 1, 0);

        level.getBoss().forEach(m -> {
            IGameEntity entity = m.spawn(bossSpawnLoc, this, true, null);
            if (entity == null) return;
            entities.add(entity.getEntity());
            addBoss((IGameLivingEntity) entity);
        });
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
        Location dungeonLoc = this.dungeonLoc.clone();
        dungeonLoc.setY(info.entrance().y);
        level.getNaturalSpawn().spawnMobs(this, info, dungeonLoc);
        currentLevel++;
        spawnPending();

        // Teleport players to the next level
        players.forEach(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null) return;
            if (gamePlayer.getState() == PlayerState.DEAD) {
                gamePlayer.revive(null, dungeonLoc);
                gamePlayer.refillHealth();
                structure.getEquipments().giveItems(player);
            } else if (gamePlayer.getState() == PlayerState.FAINTED) {
                gamePlayer.revive(null, dungeonLoc);
            }
            teleportToLevel(player);
        });
        sendLevelTitle();

        // Call the next level event
        GameNextLevelEvent event = new GameNextLevelEvent(this);
        Bukkit.getPluginManager().callEvent(event);
    }

    private void spawnPending() {
        ILevel level = structure.getLevels().get(currentLevel);
        List<PendingEnemy> pendingEnemies = this.pendingEnemies.get(level.getName());
        List<PendingShopDisplay> pendingShopDisplays = this.pendingShopDisplays.get(level.getName());

        if (pendingEnemies != null) {
            pendingEnemies.forEach(pendingEnemy -> {
                IGameEntity entity = pendingEnemy.enemy().spawn(pendingEnemy.location(), this);
                if (entity == null) return;
                entities.add(entity.getEntity());
            });
            pendingEnemies.clear();
        }

        if (pendingShopDisplays != null) {
            pendingShopDisplays.forEach(pendingShopDisplay ->
                    entities.add(ShopDisplay.spawn(pendingShopDisplay.location(), pendingShopDisplay.lootTable(), pendingShopDisplay.price())));
            pendingShopDisplays.clear();
        }
    }

    public void clearMobs() {
        entities.forEach(e -> {
            if (e != null)
                e.remove();
        });
        entities.clear();

        boss.forEach(b -> {
            if (b.getEntity() != null)
                b.getEntity().remove();
        });
        boss.clear();
    }

    public void broadcast(String message) {
        players.forEach(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null) return;
            player.sendMessage(message);
        });
    }

    public void sendTitle(String title, String subtitle) {
        sendTitle(title, subtitle, 10, 20 * 5, 20);
    }

    public void sendTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        players.forEach(gamePlayer -> {
                Player player = gamePlayer.getPlayer();
                if (player == null) return;
                player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
            }
        );
    }

    protected void sendLevelTitle() {
        ILevel level = structure.getLevels().get(currentLevel);
        sendTitle("§l§6" + Text.format("game.level-title", level.getWorldLevelName()), "§7" + level.getWorldName());
    }

    public List<IGamePlayer> getAlivePlayers() {
        List<IGamePlayer> list = new ArrayList<>();
        for (IGamePlayer player : players) {
            if (player.getState() == PlayerState.ALIVE) {
                list.add(player);
            }
        }
        return list;
    }

    public void addMoney(int amount) {
        this.money += amount;
        this.lastCollectedMoneyAmount = amount;
        this.lastCollectedMoneyTimeMillis = System.currentTimeMillis();
    }

    public void newTravellingBullet(Location location, Vector direction, double range, RaycastGun gun, LivingEntity shooter) {
        // TODO: have a list of runnables and go through them rather than creating a runnable every time
        BukkitRunnable runnable = new RaycastTravellingBullet(location, direction, range, gun, shooter);
        runnable.runTaskTimer(Shotcave.instance, 0, 1);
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

    public GameScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public Location getDungeonSpawn() {
        return dungeonSpawn;
    }

    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    public boolean isQueueStart() {
        return queueStart;
    }

}
