package fr.theobosse.shotcave.objects.entities.boss;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.game.GamePlayer;
import fr.theobosse.shotcave.objects.entities.random_enemy_class.BeeEnemy;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;

import java.util.ArrayList;

public class BeeQueen extends BeeEnemy {
    private final double detectRange = 20;

    private final double dartRange = 20;
    private final int dartDelay = 20;
    private final String dartWeaponId = "BeeBossDartGun";

    private final int swarmDelay = 80;
    private final String swarmEnemyId = "BeeSmall";
    private final Vector2i swarmAmount = new Vector2i(1, 2);

    private final int honeyDelay = 20 * 3;

    private final int phaseDuration = 20 * 20;
    private enum BeeBossPhase { DARTS, SWARM, HONEY };
    private final BeeBossPhase[] bossPhases;

    public BeeQueen(ConfigurationSection enemyConfig) {
        super(enemyConfig);

        this.bossPhases = BeeBossPhase.values();
    }

    @Override
    public IGameEntity assignProperties(Entity entity, @Nullable IGame game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) {
        IGameEntity newEntity = super.assignProperties(entity, game, isBoss, summoner, isImportant);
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
    public void run(int deltaTimeTicks, IGame game, Entity entity) {
        super.run(deltaTimeTicks, game, entity);

        if (!(entity instanceof Bee bee))
            return;

        DataManager dataManager = new DataManager(bee);

        dataManager.sub("boss-phase-timer", deltaTimeTicks);
        if (dataManager.getInt("boss-phase-timer") < 0) {
            dataManager.setInt("boss-phase", (dataManager.getInt("boss-phase") + 1) % this.bossPhases.length);
            dataManager.setInt("boss-phase-timer", phaseDuration);

        }
        int currentPhase = dataManager.getInt("boss-phase");

        switch (this.bossPhases[currentPhase]) {
            case DARTS -> shootDarts(game, deltaTimeTicks, bee, dataManager);
            case SWARM -> spawnSwarm(game, deltaTimeTicks, bee, dataManager);
            case HONEY -> spawnHoney(game, deltaTimeTicks, bee, dataManager);
        }
    }

    private void spawnHoney(IGame game, int deltaTimeTicks, Bee bee, DataManager dataManager) {
        MobConfig honeyPatch = MobConfig.getConfigEntity("HoneyPatch");
        assert honeyPatch != null;

        for (Entity nearbyEnt: bee.getNearbyEntities(10, 10, 10)) {
            if (!(nearbyEnt instanceof Player player))
                continue;
            if (!GamePlayer.isAttackable(player))
                continue;

            dataManager.sub("honey-delay", deltaTimeTicks);
            if (dataManager.getInt("honey-delay") < 0) {
                dataManager.add("honey-delay", this.honeyDelay);
                Location spawnLocation = GameUtil.findLowestSolidBlock(player.getLocation());
                honeyPatch.spawn(spawnLocation, game);
            }
        }
    }

    private void spawnSwarm(IGame game, int deltaTimeTicks, Bee bee, DataManager dataManager) {
        MobConfig swarmEnemy = MobConfig.getConfigEntity(swarmEnemyId);
        assert swarmEnemy != null;

        dataManager.sub("swarm-delay", deltaTimeTicks);
        if (dataManager.getInt("swarm-delay") < 0) {
            dataManager.setInt("swarm-delay", this.swarmDelay);
            int amount = GameMath.randint(this.swarmAmount);
            for (int i = 0; i < amount; i++) {
                swarmEnemy.spawn(bee.getLocation(), game);
            }
        }
    }

    private void shootDarts(IGame game, int deltaTimeTicks, Bee bee, DataManager dataManager) {
        dataManager.sub("dart-delay", deltaTimeTicks);

        Weapon dartWeapon = Weapon.getWeapon(this.dartWeaponId);
        if (!(dartWeapon instanceof RaycastGun dartGun))
            return;

        Player target = this.getRandomNearbyAttackablePlayer(bee, detectRange);
        if (target == null)
            return;

        dataManager.setInt("dart-delay", dartDelay);

        Location dartLocation = bee.getLocation().clone();

        dartLocation = GameUtil.getLocationPointingAt(dartLocation, target);
        float pitch = dartLocation.getPitch() + ((float) GameMath.randDouble(-10, 10));
        dartLocation.setPitch(GameMath.clamp(pitch, -45, 45));
        dartLocation.setYaw(dartLocation.getYaw() + (float) GameMath.randDouble(-10, 10));

        game.newTravellingBullet(
                dartLocation,
                dartLocation.getDirection(),
                dartRange,
                dartGun,
                bee
        );
    }

    private Player getRandomNearbyAttackablePlayer(Bee bee, double detectRange) {
        ArrayList<Player> candidateTargets = new ArrayList<>();
        for (Entity nearbyEnt: bee.getNearbyEntities(detectRange, detectRange, detectRange)) {
            if (!(nearbyEnt instanceof Player player))
                continue;
            if (!GamePlayer.isAttackable(player))
                continue;

            candidateTargets.add(player);
        }
        if (candidateTargets.isEmpty())
            return null;
        return candidateTargets.get(GameMath.randint(0, candidateTargets.size()-1));
    }
}
