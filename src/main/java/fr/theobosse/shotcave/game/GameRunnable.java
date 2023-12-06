package fr.theobosse.shotcave.game;

import fr.theobosse.shotcave.api.game.EndCause;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.generation.MazeInfo;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.*;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.manager.EntityManager;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.weapon.Gun;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.boss.BarColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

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
        game.getScoreboard().updateScoreboard();
        double spawnedMobs = game.getLevelSpawnedMobs() * (game.getLevel().getEndKillPercentage() / 100);
        double remainingMobs = spawnedMobs - (game.getLevelSpawnedMobs() - game.getRemainingMobs());

        // Update boss bar
        double percentageLeft = remainingMobs / spawnedMobs;
        updateBossBar(math.clamp(percentageLeft, 0.0, 1.0), (int) Math.round(remainingMobs));

        if (game.getPlayers().isEmpty()) {
            game.end(false, EndCause.QUIT);
            return;
        }

        if (game.getAlivePlayers().isEmpty()) {
            game.fail();
            return;
        }

        game.getEntities().removeIf(e -> e == null || e.isDead());
        List<Entity> entities = game.getEntities().stream().toList();
        for (Entity entity: entities) {
            IGameEntity gameEntity = EntityManager.getGameEntityStatic(entity);
            if (gameEntity == null)
                continue;

            // Update entity modules
            gameEntity.getMobConfig().getUpdateModules().forEach(module -> module.onUpdate(gameEntity));

            if (gameEntity instanceof IGameAlly ally && entity instanceof Mob mob) {
                IGameLivingEntity target = EntityManager.getGameLivingEntityStatic(mob.getTarget());
                if (target == null || target.isAlly()) {
                    IGameLivingEntity newTarget = GameUtil.getNearestAttackableEnemy(mob, ally.getMobConfig().getRange());
                    if (newTarget != null)
                        mob.setTarget(newTarget.getLivingEntity());
                }
            }

            // Make enemies use guns
            if (entity instanceof Mob mob && mob.getEquipment() != null) {
                IWeapon weapon = WeaponConfigManager.getWeaponStatic(mob);
                IDataContainer weaponData = WeaponConfigManager.getWeaponDataStatic(mob.getEquipment().getItemInMainHand());
                IDataContainer entityData = MobConfigManager.getDataStatic(entity);

                if (weapon instanceof Gun gun && weaponData != null && mob.getTarget() != null) {
                    entityData.sub("gun-cooldown", deltaTimeTicks);
                    if (entityData.getInt("gun-cooldown") <= 0) {
                        gun.shoot(mob);
                        weaponData.setInt("ammo", 999999);
                        entityData.add("gun-cooldown", weapon.getCooldown());
                    }
                }
            }

            // Apply effects
            if (gameEntity instanceof IGameLivingEntity gameLivingEntity) {
                gameLivingEntity.updateEffects();
            }
        }

        // State management
        if (state == LevelState.CLEARING) {
            ILevel level = game.getLevel();
            if (justCleared && remainingMobs > 0) {
                justCleared = false;
                return;
            }

            if (remainingMobs <= 0 && !justCleared) {
                if (!level.getBosses().isEmpty()) {
                    // Boss
                    state = LevelState.WAITING_BOSS;
                    game.changeBossRoom(true);

                    game.getProgressBossBar().setTitle(Text.get("game.bossbar-waiting-boss"));
                    game.getProgressBossBar().setProgress(1);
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

        if (state == LevelState.WAITING_BOSS) {
            if (game.isPlayerInsideBossRoom()) {
                state = LevelState.BOSS;
                game.spawnBoss();
            }
        }

        if (state == LevelState.BOSS) {
            if (game.getBosses().isEmpty()) {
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
            for (IGamePlayer gamePlayer : game.getPlayers()) {
                Player player = gamePlayer.getPlayer();
                if (player == null || player.isDead() || gamePlayer.isGhost())
                    continue;

                if (player.getLocation().getBlockY() < info.exit().y - 1) {
                    state = LevelState.CLEARING;
                    game.nextLevel();
                    break;
                }
            }
        }
    }

    private void updateBossBar(double percentageKilled, int remainingMobs) {
        if (state.equals(LevelState.CLEARING)) {
            game.getProgressBossBar().setProgress(math.clamp(percentageKilled, 0, 1));
            game.getProgressBossBar().setColor(BarColor.RED);
            game.getProgressBossBar().setTitle(Text.format("game.bossbar-enemies-left", remainingMobs));
        }

        if (state.equals(LevelState.BOSS)) {
            if (game.getBosses().isEmpty())
                return;

            IGameLivingEntity bossZero = game.getBosses().get(0);
            List<IGameLivingEntity> bosses = game.getBosses();
            game.getProgressBossBar().setColor(BarColor.PURPLE);

            if (!game.getBosses().isEmpty()) {
                game.getProgressBossBar().setProgress(game.getBossHealthSum() / game.getBossMaxHealthSum());
                game.getProgressBossBar().setTitle(bossZero.getName() + " · " + (int) game.getBossHealthSum() + " ❤");
            } else {
                game.getProgressBossBar().setProgress(0);
                game.getProgressBossBar().setTitle(Text.get("game.dungeon-cleared"));
            }
        }
    }

    public int getDeltaTimeTicks() {
        return deltaTimeTicks;
    }

    private enum LevelState {
        CLEARING,
        WAITING_BOSS,
        BOSS,
        CLEARED,
        ENDED
    }
}
