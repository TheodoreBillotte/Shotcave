package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.objects.ItemLore;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.util.Vector;

public class ProjectileGun extends Gun {
    private final EntityType projectile;
    private final double projectileSpeed;

    public ProjectileGun(ConfigurationSection section) {
        super(section);

        this.projectile = EntityType.valueOf(section.getString("projectile", "ARROW"));
        this.projectileSpeed = section.getDouble("projectile-speed", 2);
    }

    public void shootBullet(Player player, Vector direction) {
        World world = player.getWorld();
        Location loc = player.getEyeLocation();

        Projectile p = (Projectile) world.spawnEntity(loc, projectile);
        p.setVelocity(direction.multiply(this.getProjectileSpeed()));
    }

    public double getProjectileSpeed() {
        return projectileSpeed;
    }

    public EntityType getProjectile() {
        return projectile;
    }
}
