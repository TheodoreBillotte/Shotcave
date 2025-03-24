package fr.ninesliced.shotcave.api.object.entity;

import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.api.object.entity.module.IModuleContainer;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public interface IMobConfig extends IModuleContainer {
    String getId();
    String getName();
    String getPassengerId();

    double getSpeed();
    double getMaxHealth();
    double getKnockback();
    double getRange();
    double getHeadSize();

    int getDamage();

    boolean isEnemy();
    boolean isBaby();
    boolean isHeadshottable();
    boolean isInvisible();
    boolean requiresHeadshot();
    boolean isShowHP();
    boolean isInvulnerable();
    boolean isSilent();
    boolean isShowHPAfterDamage();
    boolean canDrown();


    ArrayList<Element> getElements();

    EntityType getEntityType();
    ILootTableContainer getLootTable();

    IGameConfigurableEntity spawn(Location loc, IGame game);
    IGameConfigurableEntity spawn(Location loc, IGame game, boolean isImportant);
    IGameConfigurableEntity spawn(Location loc, IGame game, IGameEntity summoner);
    IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, IGameEntity summoner);
    IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, IGameEntity summoner, boolean isImportant);

    ConfigurationSection getSection();

    boolean isKillOnPassengerDeath();
    ItemStack getIcon();

}
