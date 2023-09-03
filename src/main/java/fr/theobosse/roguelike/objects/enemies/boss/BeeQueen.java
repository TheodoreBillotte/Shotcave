package fr.theobosse.roguelike.objects.enemies.boss;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.enemies.RunnableEnemy;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.roguelike.objects.weapons.raycast_gun.RaycastTravellingBullet;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.GameMath;
import fr.theobosse.roguelike.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;

import java.util.ArrayList;

public class BeeQueen extends RunnableEnemy {
    private double dartRange = 20;
    private int dartDelay = 20;
    private String dartWeaponId = "BeeBossDartGun";

    private final int swarmDelay = 80;
    private final String swarmEnemyId = "BeeSmall";
    private final Vector2i swarmAmount = new Vector2i(6, 8);

    private final int honeyDelay = 20 * 3;

    private final int phaseDuration = 20 * 20;
    private enum BeeBossPhase { DARTS, SWARM, HONEY };
    private BeeBossPhase[] bossPhases;

    public BeeQueen(ConfigurationSection enemyConfig) {
        super(enemyConfig);

        this.bossPhases = BeeBossPhase.values();
    }

    @Override
    public Entity assignProperties(Entity entity, @Nullable Game game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) {
        Entity newEntity = super.assignProperties(entity, game, isBoss, summoner, isImportant);
        assert newEntity instanceof Bee;
        Bee bee = (Bee) newEntity;

        DataManager dataManager = new DataManager(bee);
        bee.setAnger(1000);

        dataManager.setInt("boss-phase", 0);
        dataManager.setInt("boss-phase-timer", phaseDuration);
        dataManager.setInt("dart-delay", 20);
        dataManager.setInt("swarm-delay", 20);
        dataManager.setInt("honey-delay", 20);

        return bee;
    }

    @Override
    public void run(int deltaTimeTicks, Entity entity) {
        if (!(entity instanceof Bee bee))
            return;

        DataManager dataManager = new DataManager(bee);

        dataManager.sub("boss-phase-timer", deltaTimeTicks);
        if (dataManager.getInt("boss-phase-timer") < 0) {
            dataManager.setInt("boss-phase", (dataManager.getInt("boss-phase") + 1) % this.bossPhases.length);
            dataManager.setInt("boss-phase-timer", phaseDuration);

        }
        int currentPhase = dataManager.getInt("boss-phase");

        spawnHoney(deltaTimeTicks, bee, dataManager);
//        switch (this.bossPhases[currentPhase]) {
//            case DARTS -> shootDarts(deltaTimeTicks, bee, dataManager);
//            case SWARM -> spawnSwarm(deltaTimeTicks, bee, dataManager);
//            case HONEY -> spawnHoney(deltaTimeTicks, bee, dataManager);
//        }
    }

    private void spawnHoney(int deltaTimeTicks, Bee bee, DataManager dataManager) {
        Enemy honeyPatch = Enemy.getEnemy("HoneyPatch");
        assert honeyPatch != null;

        for (Entity nearbyEnt: bee.getNearbyEntities(10, 10, 10)) {
            if (!(nearbyEnt instanceof Player player))
                continue;
            if (!GamePlayer.isAttackable(player))
                continue;

            dataManager.sub("honey-delay", deltaTimeTicks);
            if (dataManager.getInt("honey-delay") < 0) {
                dataManager.add("honey-delay", this.honeyDelay);
                Game game = GameManager.getGame(bee);
                honeyPatch.spawn(player.getLocation(), game);
            }
        }
    }

    private void spawnSwarm(int deltaTimeTicks, Bee bee, DataManager dataManager) {
        Enemy swarmEnemy = Enemy.getEnemy(swarmEnemyId);
        assert swarmEnemy != null;

        dataManager.sub("swarm-delay", deltaTimeTicks);
        if (dataManager.getInt("swarm-delay") < 0) {
            dataManager.setInt("swarm-delay", this.swarmDelay);
            int amount = GameMath.randint(this.swarmAmount);
            for (int i = 0; i < amount; i++) {
                swarmEnemy.spawn(bee.getLocation());
            }
        }
    }

    private void shootDarts(int deltaTimeTicks, Bee bee, DataManager dataManager) {
        dataManager.sub("dart-delay", deltaTimeTicks);

        Weapon dartWeapon = Weapon.getWeapon(this.dartWeaponId);
        if (!(dartWeapon instanceof RaycastGun dartGun))
            return;

        for (Entity nearbyEnt: bee.getNearbyEntities(10, 10, 10)) {
            if (!(nearbyEnt instanceof Player player))
                continue;
            if (!GamePlayer.isAttackable(player))
                continue;

            dataManager.setInt("dart-delay", dartDelay);

            Location dartLocation = bee.getLocation().clone();
            dartLocation = GameUtil.getLocationPointingAt(dartLocation, nearbyEnt);
            float pitch = dartLocation.getPitch() + ((float) GameMath.randDouble(-10, 10));
            dartLocation.setPitch(GameMath.clamp(pitch, -90, 90));
            dartLocation.setYaw(dartLocation.getYaw() + (float) GameMath.randDouble(-10, 10));

            BukkitRunnable runnable = new RaycastTravellingBullet(
                    dartLocation,
                    dartLocation.getDirection(),
                    dartRange,
                    dartGun,
                    bee
            );
            runnable.runTaskTimer(RogueLike.instance, 0, 1);
        }
    }
}
