package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.objects.Explosion;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

public class TNTZombie extends Enemy {
    private final double range;
    private final double explosionDamage;

    public TNTZombie(ConfigurationSection config) {
        super(config);

        this.range = config.getDouble("range", 5.0);
        this.explosionDamage = config.getDouble("explosion-damage", 15.0);
    }

    @Override
    public void die(Entity entity) {
        super.die(entity);

        if (!entity.isDead())
            Explosion.spawnFromEntity(entity, range, explosionDamage, false);
    }


    public double getRange() {
        return range;
    }
}
