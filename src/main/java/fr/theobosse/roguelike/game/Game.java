package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.manager.GameManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class Game {

    private final GameStructure structure;
    private final List<GamePlayer> players;
    private final Player host;
    private final Location startLoc;
    private GameState state;

    public Game(GameStructure structure, Player host) {
        this.structure = structure;
        this.players = new ArrayList<>();
        this.host = host;
        this.state = GameState.WAITING;

        players.add(new GamePlayer(host, this));
        GameManager.addGame(this);

        this.startLoc = new Location(structure.getWorld(), 0, 200, 0);
        Location dungeonSpawn = startLoc.clone().subtract(1, 1 - structure.getLevels().get(0).getRoomHeight(), 1);
        for (Level level : structure.getLevels()) {
            dungeonSpawn.subtract(0, level.getRoomHeight(), 0);
            level.getGenerator().generate(dungeonSpawn);
        }
        host.teleport(startLoc);
    }

    public GameState getState() {
        return state;
    }

    public GameStructure getStructure() {
        return structure;
    }

    public List<GamePlayer> getPlayers() {
        return players;
    }

    public Player getHost() {
        return host;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public void addPlayer(Player player) {
        players.add(new GamePlayer(player, this));
    }

    public void removePlayer(Player player) {
        players.removeIf(gamePlayer -> gamePlayer.getPlayer().getUniqueId().equals(player.getUniqueId()));
    }

    public GamePlayer getGamePlayer(Player player) {
        for (GamePlayer gamePlayer : players) {
            if (gamePlayer.getPlayer().getUniqueId().equals(player.getUniqueId()))
                return gamePlayer;
        }
        return null;
    }

    public void join(Player player) {
        addPlayer(player);
        // TODO: Teleport player to the game
    }

    public void leave(Player player) {
        removePlayer(player);
        // TODO: Teleport player to the lobby
    }

    public void start() {
        setState(GameState.STARTING);
        // TODO: Start the game
    }

    public enum GameState {
        WAITING,
        STARTING,
        IN_GAME,
        ENDING
    }

}
