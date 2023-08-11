package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.Explosion;
import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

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

        Explosion.spawn(entity, range, explosionDamage, false);
    }


    public double getRange() {
        return range;
    }
}
