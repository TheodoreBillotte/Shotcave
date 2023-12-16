package fr.theobosse.shotcave.api.object.entity;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.PlayerState;
import fr.theobosse.shotcave.exception.CannotWearArmorException;
import fr.theobosse.shotcave.object.armor.Armor;
import fr.theobosse.shotcave.object.armor.ArmorSlot;
import fr.theobosse.shotcave.api.game.death.ICorpse;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;

public interface IGamePlayer extends IGameAlly {

    IGame getGame();

    @Override
    boolean isHeadshottable();

    @Override
    boolean isInvisible();

    @Override
    boolean isEnemy();

    @Override
    boolean isBoss();

    OfflinePlayer getOfflinePlayer();
    @Nullable Player getPlayer();
    ICorpse getCorpse();
    PlayerState getState();
    String getName();

    boolean isGhost();
    boolean isAlive();

    void setGhost(boolean ghost);
    void setState(PlayerState state);

    void faintPlayer();
    void killPlayer();

    void revive(@Nullable IGamePlayer reviver, Location reviveLocation);
    void revive(@Nullable IGamePlayer reviver, Location reviveLocation, double reviveHealth);

    void refillHealth();

    void init();

    void reset();

    void enableGhostMode();
    void disableGhostMode();

    void hideToAllPlayers();
    void showToAllPlayers();

    boolean giveWeapon(ItemStack itemStack);
    boolean giveItem(ItemStack itemStack);

    /**
     * Swaps with armor given as parameter and returns the previously worn armor, or null if there was none. Calls
     * to this function should decide what happens to the returned value and what happens if the armor cannot be worn.
     * @param itemStack The armor to swap with.
     * @return The previously worn armor, an ItemStack with air if there was no armor previously worn, or null if there was a problem when swapping.
     * @throws CannotWearArmorException Thrown if the provided armor is invalid.
     */
    ItemStack swapArmor(ItemStack itemStack) throws CannotWearArmorException;
    // TODO: move these to igamelivingentity
    ItemStack swapArmor(ItemStack itemStack, Armor armor) throws CannotWearArmorException;
    void setArmor(ArmorSlot slot, EntityEquipment equipment, ItemStack itemStack) throws CannotWearArmorException;
    ItemStack getArmor(ArmorSlot slot, EntityEquipment equipment);
}
