package fr.theobosse.shotcave.api.object.entity;

import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.loots.ILootTableContainer;
import fr.theobosse.shotcave.api.chemistry.Element;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public interface IMobConfig {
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


    ArrayList<Element> getElements();

    ArrayList<GameEntityModule> getModules();
    ArrayList<GameEntityUpdateModule> getUpdateModules();
    boolean hasModule(Class<? extends GameEntityModule> moduleClass);

    void addModule(GameEntityModule module);
    void addUpdateModule(GameEntityModule module);
    void loadModule(Class<? extends GameEntityModule> moduleClass);

    EntityType getEntityType();
    ILootTableContainer getLootTable();

    IGameConfigurableEntity spawn(Location loc, IGame game);
    IGameConfigurableEntity spawn(Location loc, IGame game, boolean isImportant);
    IGameConfigurableEntity spawn(Location loc, IGame game, LivingEntity summoner);
    IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner);
    IGameConfigurableEntity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant);

    ConfigurationSection getSection();

    boolean isKillOnPassengerDeath();
    ItemStack getIcon();
}
