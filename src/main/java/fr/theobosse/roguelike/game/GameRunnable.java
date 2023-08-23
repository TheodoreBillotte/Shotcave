package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class GameRunnable extends BukkitRunnable {

    private final Game game;
    private boolean justCleared;
    private LevelState state;

    public GameRunnable(Game game) {
        this.game = game;
        this.justCleared = false;
        this.state = LevelState.CLEARING;
    }

    @Override
    public void run() {
        if (game.getLevelSpawnedMobs() == 0)
            game.setLevelSpawnedMobs(game.getMobs().size());

        // Update boss bar
        double percentageKilled = ((double) game.getMobs().size() / (double) game.getLevelSpawnedMobs());
        updateBossBar(percentageKilled);

        if (game.getPlayers().isEmpty()) {
            game.end();
            return;
        }

        if (game.getAlivePlayers().isEmpty()) {
            game.fail();
            return;
        }

        // Make mobs shoot
        for (Entity entity: game.getMobs()) {
            if (entity instanceof Mob mob && mob.getTarget() != null) {
                Weapon weapon = Weapon.getWeapon(mob.getTarget());
                if (weapon instanceof Gun gun) {
                    gun.shoot(mob);
                }
            }
        }

        if (state == LevelState.CLEARING) {
            if (justCleared && !isCleared(percentageKilled)) {
                justCleared = false;
                return;
            }

            if (isCleared(percentageKilled) && !justCleared) {
                Level level = game.getStructure().getLevels().get(game.getCurrentLevel());
                if (level.getBoss() != null) {
                    state = LevelState.BOSS;
                    game.spawnBoss();
                } else {
                    if (game.getCurrentLevel() >= game.getStructure().getLevels().size() - 1) {
                        state = LevelState.ENDED;
                        game.nextLevel();
                        return;
                    }
                    state = LevelState.CLEARED;
                    game.levelCleared();
                }
                justCleared = true;
            }
        }

        if (state == LevelState.BOSS) {
            if (game.getBoss() == null) {
                if (game.getCurrentLevel() >= game.getStructure().getLevels().size() - 1) {
                    state = LevelState.ENDED;
                    game.nextLevel();
                    return;
                }
                state = LevelState.CLEARED;
                game.levelCleared();
            }
        }

        if (state == LevelState.CLEARED) {
            DungeonGenerator.GenerationInfo info = game.getGenerationInfos().get(game.getCurrentLevel());
            for (GamePlayer gamePlayer : game.getPlayers()) {
                Player player = gamePlayer.getPlayer().getPlayer();
                if (player == null)
                    break;
                if (player.getLocation().getBlockY() < info.endPos().y - 1) {
                    state = LevelState.CLEARING;
                    game.nextLevel();
                    break;
                }
            }
        }
    }

    private void updateBossBar(double percentageKilled) {

        if (state.equals(LevelState.CLEARING)) {
            game.getProgressBossBar().setProgress(percentageKilled);
            game.getProgressBossBar().setTitle(Text.format("game.bossbar-enemies-left", game.getMobs().size()));

        }
        if (state.equals(LevelState.BOSS)) {
            Enemy enemy = Enemy.getEnemy(game.getBoss());

            if (enemy != null && game.getBoss() instanceof Mob mob) {
                DataManager dataManager = Enemy.getData(mob);

                game.getProgressBossBar().setProgress(dataManager.getDouble("life") / dataManager.getDouble("max-life"));
                game.getProgressBossBar().setTitle(enemy.getName() + " · " + (int) dataManager.getDouble("life") + " ❤"); // TODO: put in Text
            } else {
                game.getProgressBossBar().setProgress(0);
                game.getProgressBossBar().setTitle(Text.get("game.dungeon-cleared"));
            }
        }
    }

    private boolean isCleared(double percentageKilled) {
        return percentageKilled * 100 <= 100 - game.getStructure().getEndKillPercentage();
    }

    private enum LevelState {
        CLEARING,
        BOSS,
        CLEARED,
        ENDED
    }
}
