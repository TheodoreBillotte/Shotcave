package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.manager.IGameManager;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.tool.DataContainer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;

public class GameManager implements IGameManager {
    private static GameManager instance;

    public static GameManager getInstance() {
        if (instance == null)
            instance = new GameManager();
        return instance;
    }

    private final HashMap<String, IGame> games = new HashMap<>();
    private final HashMap<UUID, IGamePlayer> players = new HashMap<>();

    public void addGame(IGame game) {
        games.put(game.getHost().getName(), game);
    }

    public void removeGame(IGame game) {
        game.getPlayers().forEach(p -> GameManager.getInstance().removePlayer(p));
        game.getSpectators().forEach(p -> GameManager.getInstance().removePlayer(p));
        game.getPlayers().clear();
        game.getSpectators().clear();
        boolean removed = games.remove(game.getHost().getName(), game);

        Player player = game.getHost().getPlayer();
        if (removed && player != null) {
            player.sendMessage("§cThe game has been deleted, you can start a new one.");
        }
    }

    public IGamePlayer getGamePlayer(Player player) {
        if (player == null)
            return null;
        return players.get(player.getUniqueId());
    }

    public boolean isGamePlayer(Player player) {
        return getGamePlayer(player) != null;
    }

    @Nullable
    public IGame getGame(Player player) {
        IGamePlayer gamePlayer = getGamePlayer(player);
        return (gamePlayer == null) ? null : gamePlayer.getGame();
    }

    public IGame getGame(String name) {
        return games.get(name);
    }

    @Nullable
    public IGame getGame(Entity entity) {
        if (entity == null)
            return null;
        if (entity instanceof Player player) {
            return getGame(player);
        } else {
            DataContainer data = new DataContainer(entity);
            String gameName = data.getString("game");
            if (gameName == null) {
                return null;
            }
            return getGame(gameName);
        }
    }

    public HashMap<String, IGame> getGames() {
        return games;
    }

    public HashMap<UUID, IGamePlayer> getPlayers() {
        return players;
    }

    public void addPlayer(IGamePlayer player) {
        players.put(player.getOfflinePlayer().getUniqueId(), player);
    }

    public void removePlayer(IGamePlayer player) {
        players.remove(player.getOfflinePlayer().getUniqueId());
    }

    public void removePlayer(OfflinePlayer player) {
        players.remove(player.getUniqueId());
    }

    public IGameEntity getGameEntity(Entity entity) {
        if (entity == null)
            return null;
        if (entity instanceof Player player)
            return getGamePlayer(player);
        IGame game = getGame(entity);
        if (game == null) {
            return null;
        }
        return game.getEntity(entity);
    }

    public IGameLivingEntity getGameLivingEntity(Entity entity) {
        IGameEntity gameEntity = getGameEntity(entity);
        if (gameEntity instanceof IGameLivingEntity livingEntity)
            return livingEntity;
        return null;
    }

    public IGameConfigurableEntity getGameConfigurableEntity(Entity entity) {
        if (getGameEntity(entity) instanceof IGameConfigurableEntity configurableEntity)
            return configurableEntity;
        return null;
    }

    public IArmorObject getArmorObject(ItemStack itemStack) {
        if (itemStack == null)
            return null;

        DataContainer data = new DataContainer(itemStack);
        String gameName = data.getString("game");

        if (gameName == null)
            return null;

        IGame game = getGame(gameName);
        if (game == null)
            return null;

        return game.getArmor(itemStack);
    }

    public IWeaponObject getWeaponObject(ItemStack itemStack) {
        if (itemStack == null)
            return null;

        DataContainer data = new DataContainer(itemStack);
        String gameName = data.getString("game");

        if (gameName == null)
            return null;

        IGame game = getGame(gameName);
        if (game == null)
            return null;

        return game.getWeapon(itemStack);
    }
}
