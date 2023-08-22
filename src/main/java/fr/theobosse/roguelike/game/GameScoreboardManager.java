package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.ArrayList;

public class GameScoreboardManager {
    private static Scoreboard board;

    public static void load() {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        assert manager != null;

        board = manager.getMainScoreboard();

        Objective objBelowName = board.registerNewObjective("roguelike-health-belowname", Criteria.HEALTH, "❤");
        objBelowName.setDisplaySlot(DisplaySlot.BELOW_NAME);

        Objective objTabBar = board.registerNewObjective("roguelike-health-tabbar", Criteria.HEALTH, "❤");
        objTabBar.setDisplaySlot(DisplaySlot.PLAYER_LIST);
        objTabBar.setRenderType(RenderType.HEARTS);

        for (Player online : Bukkit.getOnlinePlayers()){
            addPlayer(online);
        }

//        Score score = objective.getScore(ChatColor.GREEN + "Kills:"); //Get a fake offline player
//        score.setScore(1);
    }

    public static void addPlayer(Player player) {
        player.setScoreboard(board);
        player.setHealth(player.getHealth()); //Update their healt
    }
}
