package fr.ninesliced.shotcave.object.weapon.object;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletShootEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.object.weapon.bullet.ProjectileBullet;
import fr.ninesliced.shotcave.object.weapon.config.ProjectileGun;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class ProjectileGunObject extends GunObject {
    private final ProjectileGun projectile;
    private final double projectileSpeed;
    private final EntityType projectileType;
    private final ItemStack projectileItem;

    public ProjectileGunObject(IGame game, IGun gun, ItemStack item) {
        super(game, gun, item);

        this.projectile = (ProjectileGun) gun;
        this.projectileSpeed = projectile.getProjectileSpeed();
        this.projectileType = projectile.getProjectileType();
        this.projectileItem = projectile.getProjectileItem();
    }

    @Override
    public void shootBullet(IGameEntity shooter, Location location, Vector direction) {
        ProjectileBullet bullet = new ProjectileBullet(
                shooter.getGame(),
                location,
                direction,
                this,
                shooter,
                this.getProjectileSpeed()
        );
        GameBulletShootEvent event = new GameBulletShootEvent(bullet);
        Bukkit.getPluginManager().callEvent(event);
    }

    public ProjectileGun getProjectile() {
        return projectile;
    }

    public double getProjectileSpeed() {
        return projectileSpeed;
    }

    public EntityType getProjectileType() {
        return projectileType;
    }

    public ItemStack getProjectileItem() {
        return projectileItem;
    }
}
