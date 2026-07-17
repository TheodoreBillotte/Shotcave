package fr.ninesliced.shotcave.game;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerEvent;
import fr.ninesliced.shotcave.api.game.EndCause;
import fr.ninesliced.shotcave.api.game.GameState;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.generation.MazeInfo;
import fr.ninesliced.shotcave.api.object.entity.*;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Particle;
import org.bukkit.boss.BarColor;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class GameRunnable extends BukkitRunnable {
    private final Game game;
    private final GameMath math;
    private boolean justCleared;
    private LevelState state;

    private final int deltaTimeTicks;

    public GameRunnable(Game game) {
        this.game = game;
        this.justCleared = false;
        this.state = LevelState.CLEARING;
        this.math = new GameMath(game);

        this.deltaTimeTicks = 1;
    }

    @Override
    public void run() {
        // Update UI
        game.getScoreboard().updateScoreboard();

        if (game.getState().equals(GameState.IN_GAME)) {
            stateInGame();
        }
    }

    private void stateInGame() {
        int spawnedMobs = (int) (game.getLevelSpawnedMobs() * (game.getLevel().getEndKillPercentage() / 100));
        int remainingMobs = spawnedMobs - (game.getLevelSpawnedMobs() - game.getRemainingMobs());

        double percentageLeft = ((double) remainingMobs) / ((double) spawnedMobs);
        updateBossBar(math.clamp(percentageLeft, 0.0, 1.0), remainingMobs);

        if (game.getPlayers().isEmpty()) {
            game.end(false, EndCause.QUIT);
            return;
        }

        if (game.getAlivePlayers().isEmpty()) {
            game.fail();
            return;
        }

        this.updateEntities();

        ///// STATE MANAGEMENT
        if (state == LevelState.CLEARING) {
            if (!onClearing(remainingMobs))
                return;
        }

        if (state == LevelState.WAITING_BOSS) {
            if (game.isPlayerInsideBossRoom()) {
                state = LevelState.BOSS;
                game.spawnBoss();
            }
        }

        if (state == LevelState.BOSS) {
            if (!this.onBoss())
                return;
        }

        // Progress to next level if a player has dropped into the exit hole
        if (state == LevelState.CLEARED) {
            this.onLevelCleared();
        }
//        } catch (Exception e) {

//            StackTraceElement[] li = e.getStackTrace();
//            for (StackTraceElement stackTraceElement : li) {

//            }
//        }
    }

    private boolean onClearing(int remainingMobs) {
        ILevel level = game.getLevel();
        if (justCleared && remainingMobs > 0) {
            justCleared = false;
            return false;
        }

        if (remainingMobs <= 0 && !justCleared) {
            if (!level.getBosses().isEmpty()) {
                // Boss
                state = LevelState.WAITING_BOSS;
                game.changeBossRoom(true);

                game.broadcast(Text.get("game.broadcast.waiting-boss"));
                game.getProgressBossBar().setTitle(Text.get("game.bossbar.waiting-boss"));
                game.getProgressBossBar().setProgress(1);
            } else {
                // Game end
                if (game.getCurrentLevel() >= game.getStructure().getLevels().size() - 1) {
                    state = LevelState.ENDED;
                    game.nextLevel();
                    return false;
                }
                // Game cleared
                state = LevelState.CLEARED;
                game.levelCleared();
            }
            justCleared = false;
        }
        return true;
    }

    private boolean onBoss() {
        if (game.getBosses().isEmpty()) {
            // Game end after boss killed
            if (game.getCurrentLevel() >= game.getStructure().getLevels().size() - 1) {
                state = LevelState.ENDED;
                game.nextLevel();
                return false;
            }
            state = LevelState.CLEARED;
            game.levelCleared();
        }
        return true;
    }

    private void onLevelCleared() {
        MazeInfo info = game.getGenerationInfos().get(game.getCurrentLevel());

        AtomicBoolean hasDropped = new AtomicBoolean(false);
        game.forAllTotalGamePlayers(gamePlayer -> {
            Player player = gamePlayer.getPlayer();
            if (player == null)
                return;

            if (player.getLocation().getBlockY() < info.exit().y - 1) {
                if (gamePlayer.isAlive()) {
                    if (!hasDropped.get()) {
                        state = LevelState.CLEARING;
                        game.nextLevel();
                        hasDropped.set(true);
                    }
                } else {
                    List<IGamePlayer> alivePlayers = game.getAlivePlayers();
                    if (alivePlayers.isEmpty())
                        return;
                    Player playerToTeleportTo = alivePlayers.getFirst().getPlayer();
                    if (playerToTeleportTo != null) {
                        player.teleport(playerToTeleportTo.getLocation());
                    }
                }
            }
        });
    }

    private void updateEntities() {
        for (IGameEntity entity : game.getEntities()) {
            if (!(entity instanceof IGameConfigurableEntity gameEntity))
                continue;

            // Update entity modules
            ModuleUtil.callUpdateEntityModuleEvent(new GameEntityEvent(gameEntity));

            if (gameEntity instanceof IGameAlly ally && entity.getEntity() instanceof Mob mob) {
                IGameLivingEntity target = GameManager.getInstance().getGameLivingEntity(mob.getTarget());
                if (target == null || target.isAlly() || target.isDead()) {
                    IGameLivingEntity newTarget = GameUtil.getNearestAttackableEnemy(mob.getLocation(), ally.getMobConfig().getRange());
                    if (newTarget != null)
                        mob.setTarget(newTarget.getLivingEntity());
                }
            }

            // Apply effects
            if (gameEntity instanceof IGameLivingEntity gameLivingEntity) {
                gameLivingEntity.updateEffects();
            }
        }

        for (IGamePlayer gamePlayer: game.getPlayers()) {
            if (gamePlayer.getPlayer() == null)
                continue;
            ModuleUtil.callUpdateEntityModuleEvent(new GamePlayerEvent(gamePlayer));
            gamePlayer.updateEffects();
        }
    }

    private void updateBossBar(double percentageKilled, int remainingMobs) {
        if (state.equals(LevelState.CLEARING)) {
            game.getProgressBossBar().setProgress(math.clamp(percentageKilled, 0, 1));
            game.getProgressBossBar().setColor(BarColor.RED);
            game.getProgressBossBar().setTitle(Text.format("game.bossbar.enemies-left", remainingMobs));
        }

        if (state.equals(LevelState.BOSS)) {
            if (game.getBosses().isEmpty())
                return;

            IGameLivingEntity bossZero = game.getBosses().get(0);
            game.getProgressBossBar().setColor(BarColor.PURPLE);

            if (!game.getBosses().isEmpty()) {
                game.getProgressBossBar().setProgress(game.getBossHealthSum() / game.getBossMaxHealthSum());
                game.getProgressBossBar().setTitle(bossZero.getName() + " · " + (int) game.getBossHealthSum() + " ❤");
            } else {
                game.getProgressBossBar().setProgress(0);
                game.getProgressBossBar().setTitle(Text.get("game.bossbar.dungeon-cleared"));
            }
        }
    }

    public int getDeltaTimeTicks() {
        return deltaTimeTicks;
    }

    private enum LevelState {
        /**
         * When players are still clearing mobs and the boss room isn't open yet
         */
        CLEARING,

        /**
         * When the required threshold for defeated mobs had been reached and the game is waiting for players to
         * enter the boss room
         */
        WAITING_BOSS,

        /**
         * When players are fighting the boss
         */
        BOSS,

        /**
         * When all enemies have been defeated, including the boss if there is one
         */
        CLEARED,

        /**
         * When the game has ended
         */
        ENDED
    }
}
