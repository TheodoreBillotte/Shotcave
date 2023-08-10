package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import fr.theobosse.roguelike.generation.Level;
import org.bukkit.entity.Player;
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

        game.getPlayers().forEach(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            double percentageKilled = ((double) game.getMobs().size() / (double) game.getLevelSpawnedMobs());
            game.getProgressBossBar().setProgress(percentageKilled);
            game.getProgressBossBar().setTitle(game.getMobs().size() + " enemies left");
            player.setLevel((int) (percentageKilled * 100));
        });

        if (game.getPlayers().isEmpty()) {
            game.end();
            return;
        }

        if (game.getAlivePlayers().isEmpty()) {
            game.fail();
            return;
        }

        if (state == GameState.CLEARING) {
            if (justCleared && !isCleared()) {
                justCleared = false;
                return;
            }

            if (isCleared() && !justCleared) {
                Level level = game.getStructure().getLevels().get(game.getCurrentLevel());
                if (level.getBoss() != null) {
                    state = GameState.BOSS;
                    game.spawnBoss();
                } else {
                    state = GameState.CLEARED;
                    game.levelCleared();
                }
                justCleared = true;
            }
        }

        if (state == GameState.BOSS) {
            if (game.getBoss() == null) {
                state = GameState.CLEARED;
                game.levelCleared();
            }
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
