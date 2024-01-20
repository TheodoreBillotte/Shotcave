package fr.bytebroth.shotcave.ui;

import fr.bytebroth.shotcave.api.game.GameState;
import fr.bytebroth.shotcave.api.game.IGameScoreboard;
import fr.bytebroth.shotcave.api.game.ILevel;
import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;
import fr.bytebroth.shotcave.game.Game;
import fr.bytebroth.shotcave.tool.GameUtil;
import fr.bytebroth.shotcave.tool.TextUtil;
import fr.bytebroth.shotcave.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public class GameScoreboard implements IGameScoreboard {
    private final Scoreboard serverMainBoard;
    private final Scoreboard board;
    private final Game game;
    private final Objective objSidebar;
    private ArrayList<String> sidebarLines;


    public GameScoreboard(Game game) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        assert manager != null;

        this.serverMainBoard = manager.getMainScoreboard();
        this.board = manager.getNewScoreboard();
        this.game = game;

        Objective objBelowName = this.board.registerNewObjective("roguelike-health-belowname", Criteria.HEALTH, "§c❤");
        objBelowName.setDisplaySlot(DisplaySlot.BELOW_NAME);

        Objective objTabBar = this.board.registerNewObjective("roguelike-tabbar", Criteria.DUMMY, "roguelike-tabbar");
        objTabBar.setDisplaySlot(DisplaySlot.PLAYER_LIST);

        this.objSidebar = this.board.registerNewObjective("roguelike-sidebar", Criteria.DUMMY, "§l" + Text.get("game-name"));
        this.objSidebar.setDisplaySlot(DisplaySlot.SIDEBAR);

        this.sidebarLines = new ArrayList<>(16); // Should this be a vector instead?
        for (int i = 0; i < 16; i++) {
            board.registerNewTeam("roguelike-sidebar-" + i);
            this.sidebarLines.add("");
        }
    }

    public void addPlayer(Player player) {
        if (player == null)
            return;
        player.setScoreboard(this.board);
    }
    public void resetScoreboard(Player player) {
        player.setScoreboard(this.serverMainBoard);
    }

    @NotNull
    private ArrayList<String> getNewSidebarLines() {
        GameState state = game.getState();
        if (state == null) return new ArrayList<>();

        ArrayList<String> newLines = new ArrayList<>();

        newLines.add("    ");
        if (state.equals(GameState.WAITING)) {
            newLines.add(Text.format("game.sidebar.game-mode", game.getStructure().getName()));
//            newLines.add(Text.format("game.sidebar.start-tuto"));
            newLines.add(Text.format(" ", game.getPlayers().size(), game.getStructure().getMaxPlayers()));
            newLines.add(Text.format("game.sidebar.players", game.getPlayers().size(), game.getStructure().getMaxPlayers()));

        } else if (state.equals(GameState.IN_GAME) || state.equals(GameState.ENDING)) {

            ILevel level = game.getStructure().getLevels().get(game.getCurrentLevel());
            newLines.add("§6" + Text.format("game.level-title", level.getWorldLevelName()));
            newLines.add("§7" + level.getWorldName());

            TextBar bar = new TextBar();
            bar.setBarSize(game.getStructure().getLevels().size());
            bar.setColorFilled("§7");
            bar.setColorEmpty("§8");
            bar.setSegmentFilled("■");
            bar.setSegmentEmpty("□");
            bar.setHighlightColor("§f");

            newLines.add("§7" + bar.getString(game.getCurrentLevel() + 1, game.getStructure().getLevels().size()));

            newLines.add("  ");
            newLines.add(Text.format("game.sidebar.money", game.getMoney()));
            newLines.add(Text.format("game.sidebar.time",
                    GameUtil.formatTimeMillis(System.currentTimeMillis() - game.getStartTimeMillis())
            ));
            newLines.add(" ");

        }

        for (IGamePlayer gamePlayer : game.getPlayers()) {
            Player player = gamePlayer.getPlayer();
            String name = gamePlayer.getName();

            switch (gamePlayer.getState()) {
                case ALIVE -> {
                    newLines.add(name + "§r " + Text.format("health.label", (player == null) ? 0 : ((int) Math.round(player.getHealth()))));
                }
                case REVIVING -> newLines.add(name + "§r " + Text.get("game.sidebar.reviving"));
                case FAINTED -> newLines.add(name + "§r " + Text.format("game.sidebar.fainted",
                        gamePlayer.getCorpse() == null ? "?" : (int) (gamePlayer.getCorpse().getTimeLeftMillis() / 1000))
                );
                case DEAD -> newLines.add(name + "§r " + Text.get("game.sidebar.dead"));
                case OFFLINE -> newLines.add(name + "§r " + Text.get("game.sidebar.offline"));
                default -> newLines.add(name);
            }
        }

        newLines.add("  ");
        newLines.add("§r" + Text.format("game.sidebar.spectators", game.getSpectators().size()));

        return newLines;
    }

    public void updateScoreboard() {
        ArrayList<String> newLines = this.getNewSidebarLines();

        if (newLines.size() < this.sidebarLines.size()) {
            for (int i = 0; i < 16; i++) {
                String entryName = String.valueOf(TextUtil.getColorPrefix(i));

                Team lineTeam = board.getTeam("roguelike-sidebar-" + i);
                if (lineTeam == null) {
                    continue;
                }

                this.board.resetScores(entryName);
            }
        }

        for (int i = 0; i < Math.min(16, newLines.size()); i++) {
            String line = newLines.get(i);
//            if (i >= this.sidebarLines.size()  ||  !line.equals(this.sidebarLines.get(i))) {
                String entryName = String.valueOf(TextUtil.getColorPrefix(i));

                Team lineTeam = board.getTeam("roguelike-sidebar-" + i);
                if (lineTeam == null)
                    continue;

                lineTeam.addEntry(entryName);
                lineTeam.setPrefix(line);

                objSidebar.getScore(entryName).setScore(newLines.size() - i);
//            }
        }

        this.sidebarLines = newLines;
    }

    @Override
    public Scoreboard getBoard() {
        return board;
    }

    @Override
    public ArrayList<String> getSidebarLines() {
        return sidebarLines;
    }

    public void setSidebarLines(ArrayList<String> sidebarLines) {
        // TODO FIXME REMOVEME
        this.sidebarLines = sidebarLines;
    }

    @Override
    public Game getGame() {
        return game;
    }

    @Override
    public Objective getObjSidebar() {
        return objSidebar;
    }

    @Override
    public Scoreboard getServerMainBoard() {
        return serverMainBoard;
    }
}
