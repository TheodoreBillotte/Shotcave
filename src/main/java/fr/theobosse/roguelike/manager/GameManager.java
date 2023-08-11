package fr.theobosse.roguelike.manager;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.GamePlayer;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class GameManager {

    private static final HashMap<String, Game> games = new HashMap<>();

    public static void addGame(Game game) {
        games.put(game.getHost().getName(), game);
    }

    public static void removeGame(Game game) {
        games.remove(game.getHost().getName());
    }

    public static GamePlayer getGamePlayer(Player player) {
        for (Game game : games.values()) {
            GamePlayer gamePlayer = game.getGamePlayer(player);
            if (gamePlayer != null)
                return gamePlayer;
        }
        return null;
    }

    public static boolean isGamePlayer(Player player) {
        return getGamePlayer(player) != null;
    }

    public static Game getGame(Player player) {
        GamePlayer gamePlayer = getGamePlayer(player);
        if (gamePlayer == null)
            return null;
        return gamePlayer.getGame();
    }

    public static Game getGame(String name) {
        return games.get(name);
    }

    public static HashMap<String, Game> getGames() {
        return games;
    }
}
