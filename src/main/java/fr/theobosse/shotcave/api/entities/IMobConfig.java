package fr.theobosse.shotcave.api.entities;

import fr.theobosse.shotcave.api.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.loots.ILootTableManager;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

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
    int getLifespan();
    int getMinEnemyDeathSpawn();
    int getMaxEnemyDeathSpawn();

    boolean doDeathSpawn();
    boolean isEnemy();
    boolean isBaby();
    boolean isHeadshottable();
    boolean isInvisible();
    boolean requiresHeadshot();
    boolean isShowHP();
    boolean isInvulnerable();
    boolean isFireType();
    boolean isSilent();
    int getSize();

    ArrayList<GameEntityModule> getModules();
    ArrayList<GameEntityUpdateModule> getUpdateModules();

    EntityType getEntityType();
    Particle getParticle();
    ILootTableManager getLootTableManager();
    IMobConfig getEnemyDeathSpawn();

    IGameEntity spawn(Location loc);
    IGameEntity spawn(Location loc, IGame game);
    IGameEntity spawn(Location loc, boolean isBoss);
    IGameEntity spawn(Location loc, LivingEntity summoner);
    IGameEntity spawn(Location loc, IGame game, boolean isImportant);
    IGameEntity spawn(Location loc, IGame game, LivingEntity summoner);
    IGameEntity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner);
    IGameEntity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant);

    ConfigurationSection getSection();

}
