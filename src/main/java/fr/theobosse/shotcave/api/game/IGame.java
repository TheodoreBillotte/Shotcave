package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.game.GameStructure;
import fr.theobosse.shotcave.generation.Level;
import fr.theobosse.shotcave.generation.generators.MazeInfo;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.ui.GameScoreboardManager;
import org.bukkit.Location;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Random;

public interface IGame {

    /////////////////////
    //     GETTERS     //
    /////////////////////


    String getName();
    GameState getState();
    GameStructure getStructure();
    List<IGamePlayer> getPlayers();
    IGamePlayer getHost();
    int getCurrentLevel();
    boolean isGenerationDone();
    List<MazeInfo> getGenerationInfos();
    Location getDungeonLoc();
    Location getDungeonStart();
    List<Entity> getEntities();
    Random getRandom();
    Entity getBoss();
    int getLevelSpawnedMobs();
    int getRemainingMobs();
    BossBar getProgressBossBar();
    IGamePlayer getGamePlayer(Player player);
    List<IGamePlayer> getAlivePlayers();
    int getMoney();
    int getLastCollectedMoneyAmount();
    long getLastCollectedMoneyTimeMillis();
    ArmorStand getBeginningStartTutorial();
    GameScoreboardManager getScoreboardManager();
    Location getDungeonSpawn();
    long getStartTimeMillis();
    boolean isQueueStart();


    /////////////////////
    //     SETTERS     //
    /////////////////////

    void setState(GameState state);
    void setGenerationDone(boolean generationDone);
    void setCurrentLevel(int currentLevel);
    void setLevelSpawnedMobs(int levelSpawnedMobs);
    void setRemainingMobs(int remainingMobs);
    void setBoss(Entity boss);
    void setMoney(int amount);


    /////////////////////////////
    //     ADDERS / REMOVERS   //
    /////////////////////////////

    void addLevelSpawnedMobs(int amount);
    void subLevelSpawnedMobs(int amount);
    void addPendingEnemy(Level level, PendingEnemy pendingEnemy);
    void addPendingShopDisplay(Level level, PendingShopDisplay pendingShopDisplay);
    void addRemainingMobs(int amount);
    void subRemainingMobs(int amount);
    void addPlayer(Player player);
    void removePlayer(Player player);
    void addEntity(Entity entity);
    void addMoney(int amount);
    void subMoney(int amount);


    /////////////////////////////
    //     IMPLEMENTATIONS     //
    /////////////////////////////

    void teleportToLevel(Player player);
    void join(Player player);
    void leave(Player player);
    void disband(Player player);
    void start();
    void restart();
    void end(boolean instant);
    void victory();
    void fail();
    void stop();
    void levelCleared();
    void spawnBoss();
    void nextLevel();
    void clearMobs();
    void broadcast(String message);
    void sendTitle(String title, String subtitle);
    void sendTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut);
    void newTravellingBullet(Location location, Vector direction, double range, RaycastGun gun, LivingEntity shooter);

}
