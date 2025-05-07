package fr.ninesliced.shotcave.api.object.entity;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.PlayerState;
import fr.ninesliced.shotcave.api.game.death.ICorpse;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSetStepObject;
import fr.ninesliced.shotcave.exception.CannotWearArmorException;
import fr.ninesliced.shotcave.object.armor.ArmorSlot;
import fr.ninesliced.shotcave.tool.Tuple;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.HashMap;

public interface IGamePlayer extends IGameAlly {

    IGame getGame();

    boolean isHeadshottable();
    boolean isInvisible();
    boolean isEnemy();
    boolean isBoss();

    OfflinePlayer getOfflinePlayer();
    @Nullable Player getPlayer();
    ICorpse getCorpse();
    PlayerState getState();
    String getName();

    HashMap<String, Tuple<IArmorSetStepObject, IArmorSetStepObject>> getArmorSetSteps();
    Tuple<IArmorSetStepObject, IArmorSetStepObject> getArmorSetStep(String armorSetName);
    void putArmorSetStep(String armorSetName, IArmorSetStepObject defaultSetStep, IArmorSetStepObject armorSetStep);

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
     * Swaps with armor given as parameter and returns the previously worn armor, or {@code null} if there was none. Calls
     * to this function should decide what happens to the returned value and what happens if the armor cannot be worn.
     * @param itemStack The armor to swap with.
     * @return The previously worn armor, an ItemStack with air if there was no armor previously worn, or null if there was a problem when swapping.
     * @throws CannotWearArmorException Thrown if the provided armor is invalid.
     */
    ItemStack swapArmor(ItemStack itemStack) throws CannotWearArmorException;
    ItemStack swapArmor(IArmorObject armor) throws CannotWearArmorException;
    void setArmor(ArmorSlot slot, ItemStack itemStack) throws CannotWearArmorException;
    ItemStack getArmor(ArmorSlot slot);
}
