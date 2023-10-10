package fr.theobosse.shotcave.api.entities;

import fr.theobosse.shotcave.game.Game;
import fr.theobosse.shotcave.game.PlayerState;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;

public interface IGamePlayer {

    Game getGame();
    OfflinePlayer getPlayer();

    void faintPlayer();
    void killPlayer();

    void revive(@Nullable Player reviver, Location reviveLocation);
    void revive(@Nullable Player reviver, Location reviveLocation, double reviveHealth);

    void refillHealth();
    void reset();

    void enableGhostMode();
    void disableGhostMode();

    void hideToAllPlayers();
    void showToAllPlayers();

    boolean isGhost();
    PlayerState getState();

    boolean giveWeapon(ItemStack itemStack);
    boolean giveItem(ItemStack itemStack);

}
