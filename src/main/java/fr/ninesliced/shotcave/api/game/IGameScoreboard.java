package fr.ninesliced.shotcave.api.game;

import fr.ninesliced.shotcave.game.Game;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;

public interface IGameScoreboard {

    void addPlayer(Player player);
    void resetScoreboard(Player player);
    void updateScoreboard();

    Scoreboard getBoard();

    ArrayList<String> getSidebarLines();

    Game getGame();

    Objective getObjSidebar();

    Scoreboard getServerMainBoard();
}
