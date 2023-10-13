package fr.theobosse.shotcave.api.entities;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.PlayerState;
import fr.theobosse.shotcave.game.death.Corpse;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;

public interface IGamePlayer {

    IGame getGame();
    OfflinePlayer getPlayer();
    Corpse getCorpse();
    PlayerState getState();
    String getName();
    boolean isGhost();
    boolean isAlive();

    void setGhost(boolean ghost);
    void setState(PlayerState state);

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

    boolean giveWeapon(ItemStack itemStack);
    boolean giveItem(ItemStack itemStack);

}
