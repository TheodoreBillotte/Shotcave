package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

public interface IGameManager {

    IGame getGame(String name);
    IGame getGame(Player player);
    IGame getGame(Entity entity);
    IGamePlayer getGamePlayer(Player player);
    boolean isGamePlayer(Player player);

    HashMap<String, IGame> getGames();
    HashMap<UUID, IGamePlayer> getPlayers();

    void addGame(IGame game);
    void removeGame(IGame game);

    void addPlayer(IGamePlayer player);
    void removePlayer(IGamePlayer player);

    IGameEntity getGameEntity(Entity entity);
}
