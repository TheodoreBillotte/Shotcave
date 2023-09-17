package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.generation.generators.MazeInfo;
import fr.theobosse.roguelike.objects.GameRunnableObject;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.enemies.RunnableEnemy;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameMath;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.boss.BarColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;

public class GameRunnable extends BukkitRunnable {

    private final Game game;
    private boolean justCleared;
    private LevelState state;

    private final int deltaTimeTicks;
    private ArrayList<GameRunnableObject> runnableObjects;

    public GameRunnable(Game game) {
        this.game = game;
        this.justCleared = false;
        this.state = LevelState.CLEARING;

        this.deltaTimeTicks = 1;
        this.runnableObjects = new ArrayList<>();
    }

    @Override
    public void run() {
        game.getScoreboardManager().updateScoreboard();

        // Update boss bar
        double percentageLeft = ((double) game.getRemainingMobs() / (double) game.getLevelSpawnedMobs());
//        if (percentageLeft < 0.0 || percentageLeft > 1.0)
//            DebugUtil.warning("GameRunnable.run: percentageLeft not in range [0, 1]");
        updateBossBar(GameMath.clamp(percentageLeft, 0.0, 1.0));

        if (game.getPlayers().isEmpty()) {
            game.end(false);
            return;
        }

        if (game.getAlivePlayers().isEmpty()) {
            game.fail();
            return;
        }

        for (Entity entity: game.getEntities()) {
            // Runnable entities
            if (entity.isDead())
                continue;

            Enemy enemy = Enemy.getEnemy(entity);
            if (enemy instanceof RunnableEnemy runnableEnemy) {
                runnableEnemy.run(deltaTimeTicks, game, entity);
            }

            // Make enemies use guns
            if (entity instanceof Mob mob && mob.getEquipment() != null) {
                Weapon weapon = Weapon.getWeapon(mob);
                DataManager weaponData = Weapon.getWeaponData(mob.getEquipment().getItemInMainHand());
                DataManager entityData = Enemy.getData(entity);

                if (weapon instanceof Gun gun && weaponData != null && mob.getTarget() != null) {
                    entityData.sub("gun-cooldown", deltaTimeTicks);
                    if (entityData.getInt("gun-cooldown") <= 0) {
                        gun.shoot(mob);
                        weaponData.setInt("ammo", 999999);
                        entityData.add("gun-cooldown", weapon.getCooldown());
                    }
                }
            }
        }

        // State management
        if (state == LevelState.CLEARING) {
            if (justCleared && !isCleared(percentageLeft)) {
                justCleared = false;
                return;
            }

            if (isCleared(percentageLeft) && !justCleared) {
                Level level = game.getStructure().getLevels().get(game.getCurrentLevel());
                if (level.getBoss() != null) {
                    // Boss
                    state = LevelState.BOSS;
                    game.spawnBoss();
                } else {
                    // Game end
                    if (game.getCurrentLevel() >= game.getStructure().getLevels().size() - 1) {
                        state = LevelState.ENDED;
                        game.nextLevel();
                        return;
                    }
                    // Game cleared
                    state = LevelState.CLEARED;
                    game.levelCleared();
                }
                justCleared = true;
            }
        }

        if (state == LevelState.BOSS) {
            if (game.getBoss() == null) {
                // Game end after boss killed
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
            MazeInfo info = game.getGenerationInfos().get(game.getCurrentLevel());
            for (GamePlayer gamePlayer : game.getPlayers()) {
                Player player = gamePlayer.getPlayer().getPlayer();
                if (player == null || player.isDead() || gamePlayer.isGhost)
                    continue;
                if (player.getLocation().getBlockY() < info.exit().y - 1) {
                    state = LevelState.CLEARING;
                    game.nextLevel();
                    break;
                }
            }
        }
    }

    private void updateBossBar(double percentageKilled) {

        if (state.equals(LevelState.CLEARING)) {
            game.getProgressBossBar().setProgress(GameMath.clamp(percentageKilled, 0, 1));
            game.getProgressBossBar().setColor(BarColor.YELLOW);
            game.getProgressBossBar().setTitle(Text.format("game.bossbar-enemies-left", game.getRemainingMobs()));

        }
        if (state.equals(LevelState.BOSS)) {
            Enemy enemy = Enemy.getEnemy(game.getBoss());

            if (enemy != null && game.getBoss() instanceof Mob mob) {
                DataManager dataManager = Enemy.getData(mob);

                game.getProgressBossBar().setColor(BarColor.RED);
                game.getProgressBossBar().setProgress(dataManager.getDouble("life") / dataManager.getDouble("max-life"));
                game.getProgressBossBar().setTitle(enemy.getName() + " · " + (int) dataManager.getDouble("life") + " ❤");
            } else {
                game.getProgressBossBar().setColor(BarColor.RED);
                game.getProgressBossBar().setProgress(0);
                game.getProgressBossBar().setTitle(Text.get("game.dungeon-cleared"));
            }
        }
    }

    private boolean isCleared(double percentageKilled) {
        return percentageKilled * 100 <= 100 - game.getStructure().getEndKillPercentage();
    }

    public int getDeltaTimeTicks() {
        return deltaTimeTicks;
    }

    private enum LevelState {
        CLEARING,
        BOSS,
        CLEARED,
        ENDED
    }
}
