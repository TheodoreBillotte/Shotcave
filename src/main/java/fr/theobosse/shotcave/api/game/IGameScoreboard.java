package fr.theobosse.shotcave.api.game;

import org.bukkit.entity.Player;

public interface IGameScoreboard {

    void addPlayer(Player player);
    void resetScoreboard(Player player);
    void updateScoreboard();

}
