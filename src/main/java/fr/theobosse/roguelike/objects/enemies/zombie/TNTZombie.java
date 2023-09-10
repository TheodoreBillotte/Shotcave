package fr.theobosse.roguelike.objects.enemies.zombie;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.Explosion;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class TNTZombie extends Enemy {
    private final double explosionRange;
    private final double explosionDamage;

    public TNTZombie(ConfigurationSection config) {
        super(config);

        this.explosionRange = config.getDouble("explosion-range", 5.0);
        this.explosionDamage = config.getDouble("explosion-damage", 15.0);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);

        DataManager data = new DataManager(entity);
        data.setBoolean("has-exploded", false);
        data.setBoolean("is-explosive", true);

        return entity;
    }

    @Override
    public boolean die(Entity entity) {
        boolean success = super.die(entity);

        if (!success) return false;

        DataManager data = new DataManager(entity);
        if (data.containsBoolean("has-exploded") && !data.getBoolean("has-exploded")) {
            data.setBoolean("has-exploded", true);
            Explosion.spawnFromEntity(entity, explosionRange, explosionDamage, false);
        }

        return true;
    }


    public double getExplosionRange() {
        return explosionRange;
    }
}
