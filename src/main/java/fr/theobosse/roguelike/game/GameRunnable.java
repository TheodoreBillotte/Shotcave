package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.EntityUtil;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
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

        double percentageKilled = ((double) game.getMobs().size() / (double) game.getLevelSpawnedMobs());
        if (state.equals(GameState.CLEARING)) {
            game.getProgressBossBar().setProgress(percentageKilled);
            game.getProgressBossBar().setTitle(Text.format("game.bossbar-enemies-left", game.getMobs().size()));

        } else if (state.equals(GameState.BOSS) && game.getBoss() != null && game.getBoss() instanceof Mob mob) {
            game.getProgressBossBar().setProgress(mob.getHealth() / EntityUtil.getMaxHeath(mob));
            Enemy enemy = Enemy.getEnemy(mob);
            if (enemy != null)
                game.getProgressBossBar().setTitle(enemy.getName() + " - " + (int) mob.getHealth() + " ❤"); // TODO: put in Text
            else
                DebugUtil.warning("GameRunnable.run: level boss is not a registered enemy");
        }

        if (game.getPlayers().isEmpty()) {
            game.end();
            return;
        }

        if (game.getAlivePlayers().isEmpty()) {
            game.fail();
            return;
        }

        if (state == GameState.CLEARING) {
            if (justCleared && !isCleared(percentageKilled)) {
                justCleared = false;
                return;
            }

            if (isCleared(percentageKilled) && !justCleared) {
                Level level = game.getStructure().getLevels().get(game.getCurrentLevel());
                if (level.getBoss() != null) {
                    state = GameState.BOSS;
                    game.spawnBoss();
                } else {
                    if (game.getCurrentLevel() >= game.getStructure().getLevels().size() - 1) {
                        state = GameState.ENDED;
                        game.nextLevel();
                        return;
                    }
                    state = GameState.CLEARED;
                    game.levelCleared();
                }
                justCleared = true;
            }
        }

        if (state == GameState.BOSS) {
            if (game.getBoss() == null) {
                if (game.getCurrentLevel() >= game.getStructure().getLevels().size() - 1) {
                    state = GameState.ENDED;
                    game.nextLevel();
                    return;
                }
                state = GameState.CLEARED;
                game.levelCleared();
            }
        }

        if (state == GameState.CLEARED) {
            DungeonGenerator.GenerationInfo info = game.getGenerationInfos().get(game.getCurrentLevel());
            for (GamePlayer gamePlayer : game.getPlayers()) {
                Player player = gamePlayer.getPlayer().getPlayer();
                if (player == null) return;
                if (player.getLocation().getBlockY() < info.endPos().y) {
                    state = GameState.CLEARING;
                    game.nextLevel();
                    break;
                }
            }
        }
    }

    private boolean isCleared(double percentageKilled) {
        return percentageKilled * 100 <= 100 - game.getStructure().getEndKillPercentage();
    }

    private enum GameState {
        CLEARING,
        BOSS,
        CLEARED,
        ENDED
    }
}
