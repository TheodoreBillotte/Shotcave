package fr.bytebroth.shotcave.api.game;

import fr.bytebroth.shotcave.game.GameStructure;
import fr.bytebroth.shotcave.game.Lobby;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;

public interface IGameStructure {
    ArrayList<ILevel> getLevels();
    IGameEquipment getEquipments();
    String getName();
    boolean canRegen();
    @NotNull World getWorld();
    Lobby getLobby();
    int getDungeonSize();
    boolean isFriendlyFire();
    int getDungeonHeight();
    int getMaxPlayers();
    int getMinPlayers();
    int getMaxWeapons();
    boolean hasPlayerGlowing();

    GameMode getGameMode();

    int getKeySlot();
}
