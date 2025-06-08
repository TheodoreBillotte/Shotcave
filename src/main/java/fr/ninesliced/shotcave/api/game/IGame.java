package fr.ninesliced.shotcave.api.game;

import fr.ninesliced.shotcave.api.generation.MazeInfo;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.tool.Cuboidi;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.Recti;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public interface IGame {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    String getName();

    int getCurrentLevel();
    int getLevelSpawnedMobs();
    int getRemainingMobs();
    int getLastCollectedMoneyAmount();
    int getMoney();

    long getStartTimeMillis();
    long getLastCollectedMoneyTimeMillis();

    @Nullable
    ILootCrate getLootCrate(Block block);

    void removeLootCrate(Block block);

    boolean isInBounds(Location location);
    boolean isPlayerInsideBossRoom();
    boolean isGenerationDone();
    boolean isQueueStart();

    Random getRandom();
    GameMath getMath();


    MazeInfo getCurrentGenerationInfo();

    Location getDungeonLoc();
    Location getDungeonStart();
    Location getDungeonSpawn();
    List<IGameLivingEntity> getBosses();
    BossBar getProgressBossBar();
    ArmorStand getBeginningStartTutorial();

    IGamePlayer getGamePlayer(Player player);
    IGamePlayer getGamePlayer(UUID uuid);
    IGameScoreboard getScoreboard();
    GameState getState();
    JoinStatus getJoinStatus();
    IGameStructure getStructure();
    IGamePlayer getHost();
    ILevel getLevel();

    IGameEntity getEntity(Entity entity);
    IGameEntity getEntity(UUID entityId);
    Collection<IGameEntity> getEntities();
    HashMap<UUID, IGameEntity> getEntitiesMap();

    IArmorObject getArmor(UUID armorId);
    IArmorObject getArmor(ItemStack itemStack);
    Collection<IArmorObject> getArmors();
    HashMap<UUID, IArmorObject> getArmorMap();

    IWeaponObject getWeapon(UUID weaponId);
    IWeaponObject getWeapon(ItemStack itemStack);
    Collection<IWeaponObject> getWeapons();
    HashMap<UUID, IWeaponObject> getWeaponMap();

    List<IGamePlayer> getPlayers();
    List<IGamePlayer> getSpectators();

    List<String> getPlayerNames();
    List<MazeInfo> getGenerationInfos();
    List<IGamePlayer> getAlivePlayers();

    ContextVariables getContextVariables();


      /////////////////////
     //     SETTERS     //
    /////////////////////

    void setState(GameState state);
    void setGenerationDone(boolean generationDone);
    void setCurrentLevel(int currentLevel);
    void setLevelSpawnedMobs(int levelSpawnedMobs);
    void setRemainingMobs(int remainingMobs);
    void setMoney(int amount);


      /////////////////////////////
     //     ADDERS / REMOVERS   //
    /////////////////////////////

    void addLevelSpawnedMobs(int amount);
    void subLevelSpawnedMobs(int amount);
    void addPendingEnemy(ILevel level, PendingEnemy pendingEnemy);
    void addPendingShopDisplay(ILevel level, PendingShopDisplay pendingShopDisplay);
    void addRemainingMobs(int amount);
    void subRemainingMobs(int amount);
    void addPlayer(Player player);
    void addSpectator(Player player);

    boolean hasPlayer(IGamePlayer gamePlayer);

    boolean hasPlayer(Player player);

    void removePlayer(Player player);
    void removeSpectator(Player player);
    void addEntity(IGameEntity entity);
    void addArmor(IArmorObject armor);
    void addWeapon(IWeaponObject weapon);
    void addAllEntities(List<? extends IGameEntity> entitiesList);
    void removeEntity(IGameEntity entity);
    void addMoney(int amount);

    void subMoney(int amount);
    void addBoss(IGameLivingEntity boss);
    void removeBoss(IGameLivingEntity boss);
    void addAllPassengersAsBosses(IGameEntity gameEntity);


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    void teleportToLevel(Player player);
    boolean join(Player player);
    void spectate(Player player);
    void leave(Player player);

    void kick(Player player);

    void disband(Player player);
    boolean start();
    void restart();
    void end(boolean instant, EndCause cause);
    void victory();
    void fail();
    void stop();
    void stop(boolean instant);
    void levelCleared();

    void levelGenerated();
    void levelCleaned();

    Recti getBossActivationBounds();
    Cuboidi getBossRoomBounds();
    int getBossRoomWaterLevel();
    void setBossRoomWaterLevel(int newLevel);

    void spawnBoss();
    void nextLevel();
    void clearMobs();

    void teleportToMainLobby(Player player);
    void teleportToGameLobby(Player player);

    void broadcast(String message);
    void sendTitle(String title, String subtitle);
    void sendTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut);

    void registerLootCrate(ILootCrate lootCrate, Block block, ILevel level);
    HashMap<ILevel, HashMap<Block, ILootCrate>> getLootCrates();
    HashMap<Block, ILootCrate> getLootCrates(int level);
    boolean isLootCrate(Block clickedBlock, ILevel level);

    void sendCreationMessages(Player player);
}
