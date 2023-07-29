package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import fr.theobosse.roguelike.generation.Level;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

public class GameRunnable extends BukkitRunnable {

    private final Game game;
    private boolean justCleared;
    private GameState state;

    public GameRunnable(Game game) {
        this.game = game;
        this.justCleared = false;
        this.state = GameState.CLEARING;
    }

    @Override
    public void run() {
        if (game.getLevelSpawnedMobs() == 0)
            game.setLevelSpawnedMobs(game.getMobs().size());
        game.getPlayers().forEach(gamePlayer -> gamePlayer.getPlayer().setLevel((int) ((double) game.getMobs().size() / (double) game.getLevelSpawnedMobs() * 100)));

        if (game.getPlayers().isEmpty()) {
            game.end();
            return;
        }

        if (justCleared && !isCleared() && state == GameState.CLEARING) {
            justCleared = false;
            return;
        }

        if (isCleared() && !justCleared && state == GameState.CLEARING) {
            state = GameState.CLEARED;
            game.levelCleared();
            justCleared = true;
        }

        if (state == GameState.CLEARED) {
            DungeonGenerator.GenerationInfo info = game.getGenerationInfos().get(game.getCurrentLevel());
            for (GamePlayer gamePlayer : game.getPlayers()) {
                if (gamePlayer.getPlayer().getLocation().getBlockY() < info.endPos().y) {
                    state = GameState.CLEARING;
                    game.nextLevel();
                    break;
                }
            }
        }
    }

    private boolean isCleared() {
        return (double) game.getMobs().size() / (double) game.getLevelSpawnedMobs() * 100 <= 100 - game.getStructure().getEndKillPercentage();
    }

    private enum GameState {
        CLEARING,
        CLEARED,
        BOSS
    }
}
