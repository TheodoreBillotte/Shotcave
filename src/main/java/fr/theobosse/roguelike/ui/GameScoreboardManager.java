package fr.theobosse.roguelike.ui;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.tools.GameUtil;
import fr.theobosse.roguelike.tools.TextUtil;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.ArrayList;

public class GameScoreboardManager {
    private Scoreboard serverMainBoard;
    private Scoreboard board;
    private Game game;
    private Objective objBelowName;
    private Objective objTabBar;
    private Objective objSidebar;
    private ArrayList<String> sidebarLines;

    private int j = 0;


    public GameScoreboardManager(Game game) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        assert manager != null;

        this.serverMainBoard = manager.getMainScoreboard();
        this.board = manager.getNewScoreboard();
        this.game = game;

        this.objBelowName = this.board.registerNewObjective("roguelike-health-belowname", Criteria.HEALTH, "§c❤");
        this.objBelowName.setDisplaySlot(DisplaySlot.BELOW_NAME);

        this.objTabBar = this.board.registerNewObjective("roguelike-tabbar", Criteria.DUMMY, "roguelike-tabbar");
        this.objTabBar.setDisplaySlot(DisplaySlot.PLAYER_LIST);

        this.objSidebar = this.board.registerNewObjective("roguelike-sidebar", Criteria.DUMMY, "§l" + Text.get("game-name"));
        this.objSidebar.setDisplaySlot(DisplaySlot.SIDEBAR);

        this.sidebarLines = new ArrayList<>();

        for (int i = 0; i < 16; i++) {
            board.registerNewTeam("roguelike-sidebar-" + i);
            this.sidebarLines.add("");
        }
    }

    public void addPlayer(Player player) {
        player.setScoreboard(this.board);
    }
    public void resetScoreboard(Player player) {
        player.setScoreboard(this.serverMainBoard);
    }


    private ArrayList<String> setSidebarLines() {
//        for (Player player: Bukkit.getOnlinePlayers()) {
//            Score score = this.objTabBar.getScore(player.getPlayerListName());
//            score.setScore(69);
//        }

        ArrayList<String> newLines = new ArrayList<>();

        newLines.add("   ");

        Level level = game.getStructure().getLevels().get(game.getCurrentLevel());
        newLines.add("§l§6" + Text.format("game.level-title", level.getWorldLevelName()));
        newLines.add("§7" + level.getWorldName());
        // TODO: show world in "1-3" form

        newLines.add("  ");
        newLines.add(Text.format("game.sidebar.money", game.getMoney()));
        newLines.add(Text.format("game.sidebar.time",
                GameUtil.formatTimeMillis(System.currentTimeMillis() - game.getStartTimeMillis())
        ));
        newLines.add(" ");

        for (GamePlayer gamePlayer: game.getPlayers()) {
            Player player = gamePlayer.getPlayer().getPlayer();
            if (player == null)
                continue;

            switch (gamePlayer.state) {
                case ALIVE -> newLines.add(player.getName() + "§r " + Text.format("health.label", (int) Math.round(player.getHealth())));
                case REVIVING -> newLines.add(player.getName() + "§r " + Text.get("game.sidebar.reviving"));
                case FAINTED -> newLines.add(player.getName() + "§r " + Text.format("game.sidebar.fainted", (int) (gamePlayer.corpse.getTimeLeftMillis()/1000) ));
                case DEAD -> newLines.add(player.getName() + "§r " + Text.get("game.sidebar.dead"));
                case SPECTATOR -> newLines.add(player.getName() + "§r " + Text.get("game.sidebar.spectator"));
            }
        }

        return newLines;
    }

    public void updateScoreboard() {
        ArrayList<String> newLines = this.setSidebarLines();

//        this.board.clearSlot(DisplaySlot.SIDEBAR);
        for (int i = 0; i < Math.min(16, newLines.size()); i++) {
            String line = newLines.get(i);
            if (i >= this.sidebarLines.size()  ||  !line.equals(this.sidebarLines.get(i))) {
                this.board.resetScores(line);
                String teamName = String.valueOf(TextUtil.getColorPrefix(i));

                Team lineTeam = board.getTeam("roguelike-sidebar-" + i);
                lineTeam.addEntry(teamName);
                lineTeam.setPrefix(line);

                objSidebar.getScore(teamName).setScore(newLines.size() - i);
            }

//            Score score = this.objSidebar.getScore(line);
//
//            score.setScore(this.sidebarLines.size() - i);
        }

        this.sidebarLines = newLines;
    }
}
