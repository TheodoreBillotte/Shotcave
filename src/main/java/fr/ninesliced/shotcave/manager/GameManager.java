package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.manager.IGameManager;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.tool.DataContainer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;

public class GameManager implements IGameManager {

    private static final HashMap<String, IGame> games = new HashMap<>();
    private static final HashMap<UUID, IGamePlayer> players = new HashMap<>();

    public static void addGameStatic(IGame game) {
        games.put(game.getHost().getName(), game);
    }

    public static void removeGameStatic(IGame game) {
        game.getPlayers().forEach(GameManager::removePlayerStatic);
        game.getPlayers().clear();
        games.remove(game.getHost().getName());

        Player player = game.getHost().getPlayer();
        if (player != null) {
            player.sendMessage("§cThe game has been deleted, you can start a new one.");
        }
    }

    public static IGamePlayer getGamePlayerStatic(Player player) {
        if (player == null)
            return null;
        return players.get(player.getUniqueId());
    }

    public static boolean isGamePlayerStatic(Player player) {
        return getGamePlayerStatic(player) != null;
    }

    @Nullable
    public static IGame getGameStatic(Player player) {
        IGamePlayer gamePlayer = getGamePlayerStatic(player);
        return (gamePlayer == null) ? null : gamePlayer.getGame();
    }

    public static IGame getGameStatic(String name) {
        return games.get(name);
    }

    @Nullable
    public static IGame getGameStatic(Entity entity) {
        if (entity == null)
            return null;
        if (entity instanceof Player player) {
            return getGameStatic(player);
        } else {
            DataContainer data = new DataContainer(entity);
            String gameName = data.getString("game");
            if (gameName == null) {
                return null;
            }
            return getGameStatic(gameName);
        }
    }

    public static HashMap<String, IGame> getGamesStatic() {
        return games;
    }

    public static HashMap<UUID, IGamePlayer> getPlayersStatic() {
        return players;
    }

    public static void addPlayerStatic(IGamePlayer player) {
        players.put(player.getOfflinePlayer().getUniqueId(), player);
    }

    public static void removePlayerStatic(IGamePlayer player) {
        players.remove(player.getOfflinePlayer().getUniqueId());
    }

    public static void removePlayerStatic(OfflinePlayer player) {
        players.remove(player.getUniqueId());
    }

    public static IGameEntity getGameEntityStatic(Entity entity) {
        if (entity == null)
            return null;
        if (entity instanceof Player player)
            return getGamePlayerStatic(player);
        IGame game = getGameStatic(entity);
        if (game == null) {
            return null;
        }
        return game.getEntity(entity);
    }

    public static IGameLivingEntity getGameLivingEntityStatic(Entity entity) {
        IGameEntity gameEntity = getGameEntityStatic(entity);
        if (gameEntity instanceof IGameLivingEntity livingEntity)
            return livingEntity;
        return null;
    }

    public static IGameConfigurableEntity getGameConfigurableEntityStatic(Entity entity) {
        if (getGameEntityStatic(entity) instanceof IGameConfigurableEntity configurableEntity)
            return configurableEntity;
        return null;
    }

    @Override
    public IGame getGame(String name) {
        return getGameStatic(name);
    }

    @Override
    public IGame getGame(Player player) {
        return getGameStatic(player);
    }

    @Override
    public IGame getGame(Entity entity) {
        return getGameStatic(entity);
    }

    @Override
    public IGamePlayer getGamePlayer(Player player) {
        return getGamePlayerStatic(player);
    }

    @Override
    public boolean isGamePlayer(Player player) {
        return isGamePlayerStatic(player);
    }

    @Override
    public HashMap<String, IGame> getGames() {
        return getGamesStatic();
    }

    @Override
    public HashMap<UUID, IGamePlayer> getPlayers() {
        return getPlayersStatic();
    }

    @Override
    public void addGame(IGame game) {
        addGameStatic(game);
    }

    @Override
    public void removeGame(IGame game) {
        removeGameStatic(game);
    }

    @Override
    public void addPlayer(IGamePlayer player) {
        addPlayerStatic(player);
    }

    @Override
    public void removePlayer(IGamePlayer player) {
        removePlayerStatic(player);
    }

    @Override
    public IGameEntity getGameEntity(Entity entity) {
        return getGameEntityStatic(entity);
    }
}
