package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.DamageReason;
import fr.theobosse.roguelike.objects.Explosion;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.xml.crypto.Data;

public class TNTZombie extends Enemy {
    private final double range;
    private final double explosionDamage;

    public TNTZombie(ConfigurationSection config) {
        super(config);

        this.range = config.getDouble("range", 5.0);
        this.explosionDamage = config.getDouble("explosion-damage", 15.0);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, Player summoner) {
        Entity entity = super.spawn(loc, game, isBoss, summoner);

        DataManager data = new DataManager(entity);
        data.setBoolean("has-exploded", false);

        return entity;
    }

    @Override
    public boolean die(Entity entity) {
        boolean success = super.die(entity);

        if (!success) return false;

        DataManager data = new DataManager(entity);
        if (data.containsBoolean("has-exploded") && !data.getBoolean("has-exploded")) {
            data.setBoolean("has-exploded", true);
            Explosion.spawnFromEntity(entity, range, explosionDamage, false);
        }

        return true;
    }


    public double getRange() {
        return range;
    }
}
