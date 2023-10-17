package fr.theobosse.shotcave.objects.entities.random_enemy_class;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.game.GamePlayer;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.entities.RunnableEnemy;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Witch;

public class BatEnemy extends RunnableEnemy {
    public BatEnemy(ConfigurationSection enemyConfig) {
        super(enemyConfig);
    }

//    @Override
//    public Entity assignProperties(Entity entity, @Nullable Game game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) {
//        super.assignProperties(entity, game, isBoss, summoner, isImportant);
//    }

    @Override
    public void run(int deltaTimeTicks, IGame game, Entity entity) {
        for (Entity nearbyEnt: entity.getNearbyEntities(this.getRange(), this.getRange(), this.getRange())) {
            if (nearbyEnt instanceof Player player && GamePlayer.isAttackable(player)) {
                this.convertToWitch(entity);
            }
        }
    }

    private void convertToWitch(Entity entity) {
        MobConfig witchEnemy = MobConfig.getConfigEntity("WitchEnemy");
        assert witchEnemy != null;

        Location spawnLoc = GameUtil.findLowestSolidBlock(entity.getLocation());
        Entity spawnedEnt = witchEnemy.spawn(spawnLoc, GameManager.getGame(entity), true);
        assert spawnedEnt instanceof Witch;
        Witch witch = (Witch) spawnedEnt;
        entity.getWorld().spawnParticle(
                Particle.EXPLOSION_NORMAL,
                spawnLoc.clone().add(0, witch.getWidth()/2, 0), 50,
                witch.getWidth()/2, witch.getHeight()/2, witch.getWidth()/2, 0
        );

        this.kill(entity);
    }
}
