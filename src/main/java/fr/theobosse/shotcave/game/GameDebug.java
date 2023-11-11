package fr.theobosse.shotcave.game;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.event.game.GameStartEvent;
import fr.theobosse.shotcave.api.game.EndCause;
import fr.theobosse.shotcave.api.game.GameState;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.generation.MazeInfo;
import fr.theobosse.shotcave.api.generation.generator.IDungeonGenerator;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.*;

import java.util.logging.Level;

public class GameDebug extends Game {
    public GameDebug(GameStructure structure, Player host) {
        this(structure, host, true);
    }

    public GameDebug(GameStructure structure, Player host, boolean queueStart) {
        super(structure, host, true);
        Bukkit.getScheduler().runTask(Shotcave.instance, () -> {
            this.addGamePlayer(this.host);
        });
    }

    @Override
    public void generateLevel() {
    }

    @Override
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
        this.players.add(gamePlayer);
    }

    public void start() {
        // Call the start event
        GameStartEvent event = new GameStartEvent(this);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        Player host = this.host.getPlayer();
        if (host == null) return;

        if (state != GameState.WAITING) {
            host.sendMessage(Text.get("game.already-started"));
            return;
        }

        this.startTimeMillis = System.currentTimeMillis();
        this.beginningStartTutorial.remove();

        setState(GameState.IN_GAME);
        levelSpawnedMobs = entities.size();

        // Setup players
        setupPlayers();
        runnable.runTaskTimer(Shotcave.instance, 20, runnable.getDeltaTimeTicks());
    }

    protected void addGamePlayer(GamePlayer gamePlayer) {
        GameManager.addPlayer(gamePlayer);
        gamePlayer.reset();
        players.add(gamePlayer);
    }

    @Override
    protected void setupPlayers() {
        this.sendLevelTitle();
        players.forEach(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null) return;

            player.setGlowing(true);
            gamePlayer.reset();
            gamePlayer.refillHealth();
            this.scoreboardManager.addPlayer(player);

//            this.progressBossBar.addPlayer(player);
//            this.structure.getEquipments().giveItems(player);
        });
    }

    @Override
    public void restart() {
        end(true, EndCause.RESTART);

        this.levelSpawnedMobs = 0;
        this.remainingMobs = 0;
        this.queueStart = false;
        this.generationDone = false;
        this.money = 0;
        this.currentLevel = 0;
        this.state = GameState.WAITING;
    }

    @Override
    protected void exit() {
        players.forEach(gamePlayer -> {
            gamePlayer.reset();
            if (gamePlayer.getCorpse() != null)
                gamePlayer.getCorpse().getRunnable().stop();
            Player player = gamePlayer.getPlayer();
            if (player == null) return;
            player.setGlowing(false);
            GameManager.removePlayer(gamePlayer);
            this.scoreboardManager.resetScoreboard(player);
        });
        this.players.clear();
        this.progressBossBar.removeAll();
//        GameManager.removeGame(this);
    }

    @Override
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
            GameManager.removePlayer(gamePlayer);
        });
        GameManager.removeGame(this);
    }

    @Override
    public void spawnBoss() {
        return;
    }

    @Override
    public void nextLevel() {
        return;
    }

    @Override
    public void teleportToLevel(Player player) {

    }

}
