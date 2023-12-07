package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.game.Lobby;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public interface IGameStructure {
    ArrayList<ILevel> getLevels();
    IGameDifficulty getDifficulty();
    IGameEquipment getEquipments();
    String getName();
    boolean canRegen();
    @NotNull World getWorld();
    Lobby getLobby();
    int getDungeonSize();
    boolean isFriendlyFire();
    int getDungeonHeight();
    int getMobSpawnProtection();
    int getMaxPlayers();
    int getMinPlayers();
    int getMaxWeapons();
    boolean hasPlayerGlowing();
}
