package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Witch;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public class BatEnemy extends RunnableEnemy {
    public BatEnemy(ConfigurationSection enemyConfig) {
        super(enemyConfig);
    }

//    @Override
//    public Entity assignProperties(Entity entity, @Nullable Game game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) {
//        super.assignProperties(entity, game, isBoss, summoner, isImportant);
//    }

    @Override
    public void run(int deltaTimeTicks, Game game, Entity entity) {
        for (Entity nearbyEnt: entity.getNearbyEntities(this.getRange(), this.getRange(), this.getRange())) {
            if (nearbyEnt instanceof Player player && GamePlayer.isAttackable(player)) {
                this.convertToWitch(entity);
            }
        }
    }

    private void convertToWitch(Entity entity) {
        Enemy witchEnemy = Enemy.getEnemy("WitchEnemy");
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

        this.die(entity);
    }
}
