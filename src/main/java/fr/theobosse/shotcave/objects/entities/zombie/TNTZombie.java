package fr.theobosse.shotcave.objects.entities.zombie;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.objects.Explosion;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class TNTZombie extends MobConfig {
    private final double explosionRange;
    private final double explosionDamage;

    public TNTZombie(ConfigurationSection config) {
        super(config);

        this.explosionRange = config.getDouble("explosion-range", 5.0);
        this.explosionDamage = config.getDouble("explosion-damage", 15.0);
    }

    @Override
    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);

        DataManager data = new DataManager(entity);
        data.setBoolean("has-exploded", false);

        return entity;
    }

    @Override
    public boolean kill(Entity entity) {
        boolean success = super.kill(entity);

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
