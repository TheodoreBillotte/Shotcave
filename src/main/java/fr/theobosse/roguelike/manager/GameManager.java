package fr.theobosse.roguelike.manager;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class GameManager {

    private static final List<Game> games = new ArrayList<>();

    public static void addGame(Game game) {
        games.add(game);
    }

    public static void removeGame(Game game) {
        games.remove(game);
    }

    public static GamePlayer getGamePlayer(Player player) {
        for (Game game : games) {
            GamePlayer gamePlayer = game.getGamePlayer(player);
            if (gamePlayer != null)
                return gamePlayer;
        }
        return null;
    }

    public static Game getGame(Player player) {
        GamePlayer gamePlayer = getGamePlayer(player);
        if (gamePlayer == null)
            return null;
        return gamePlayer.getGame();
    }

    public static List<Game> getGames() {
        return games;
    }
}
