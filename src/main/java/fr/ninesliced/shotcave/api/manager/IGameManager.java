package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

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
    IWeaponObject getWeaponObject(ItemStack itemStack);
    IArmorObject getArmorObject(ItemStack itemStack);
}
