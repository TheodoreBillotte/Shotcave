package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.game.GamePlayer;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;

public class GameManager {

    private static final HashMap<String, IGame> games = new HashMap<>();
    private static final HashMap<UUID, IGamePlayer> players = new HashMap<>();

    public static void addGame(IGame game) {
        games.put(game.getHost().getName(), game);
    }

    public static void removeGame(IGame game) {
        game.getPlayers().forEach(GameManager::removePlayer);
        game.getPlayers().clear();
        games.remove(game.getHost().getName());
    }

    public static IGamePlayer getGamePlayer(Player player) {
        if (player == null)
            return null;
        return players.get(player.getUniqueId());
    }

    public static boolean isGamePlayer(Player player) {
        return getGamePlayer(player) != null;
    }

    @Nullable
    public static IGame getGame(Player player) {
        IGamePlayer gamePlayer = getGamePlayer(player);
        return (gamePlayer == null) ? null : gamePlayer.getGame();
    }

    public static IGame getGame(String name) {
        return games.get(name);
    }

    @Nullable
    public static IGame getGame(Entity entity) {
        if (entity == null)
            return null;
        if (entity instanceof Player player) {
            return getGame(player);
        } else {
            DataContainer data = new DataContainer(entity);
            String gameName = data.getString("game");
            if (gameName == null)
                return null;
            return getGame(gameName);
        }
    }

    public static HashMap<String, IGame> getGames() {
        return games;
    }

    public static HashMap<UUID, IGamePlayer> getPlayers() {
        return players;
    }

    public static void addPlayer(GamePlayer player) {
        players.put(player.getOfflinePlayer().getUniqueId(), player);
    }

    public static void removePlayer(IGamePlayer player) {
        players.remove(player.getOfflinePlayer().getUniqueId());
    }
}
