package fr.theobosse.roguelike.manager;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.entity.Entity;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;

public class GameManager {

    private static final HashMap<String, Game> games = new HashMap<>();
    private static final HashMap<UUID, GamePlayer> players = new HashMap<>();

    public static void addGame(Game game) {
        games.put(game.getHost().getName(), game);
    }

    public static void removeGame(Game game) {
        games.remove(game.getHost().getName());
    }

    public static GamePlayer getGamePlayer(Player player) {
        if (player == null)
            return null;
        return players.get(player.getUniqueId());
    }

    public static boolean isGamePlayer(Player player) {
        return getGamePlayer(player) != null;
    }

    @Nullable
    public static Game getGame(Player player) {
        GamePlayer gamePlayer = getGamePlayer(player);
        return gamePlayer == null ? null : gamePlayer.getGame();
    }

    public static Game getGame(String name) {
        return games.get(name);
    }

    @Nullable
    public static Game getGame(Entity entity) {
        if (entity == null)
            return null;
        if (entity instanceof Player player) {
            return getGame(player);
        } else {
            DataManager data = new DataManager(entity);
            String gameName = data.getString("game");
            if (gameName == null)
                return null;
            return getGame(gameName);
        }
    }

    public static HashMap<String, Game> getGames() {
        return games;
    }

    public static void addPlayer(GamePlayer player) {
        players.put(player.player.getUniqueId(), player);
    }

    public static void removePlayer(GamePlayer player) {
        players.remove(player.player.getUniqueId());
    }
}
