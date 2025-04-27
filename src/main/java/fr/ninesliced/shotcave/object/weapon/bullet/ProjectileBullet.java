package fr.ninesliced.shotcave.object.weapon.bullet;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletTravelEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.object.weapon.config.ProjectileGun;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.VersionMapper;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class ProjectileBullet extends Bullet {
    private final Projectile projectile;
    private Location previousLocation;

    private EntityType projectileType;
    private int projectileSpeed;
    private ItemStack projectileItem;

    public ProjectileBullet(IGame game, Location bulletLoc, Vector bulletDir, IGunObject weapon, IGameEntity shooter, double bulletSpeed) {
        super(game, bulletLoc, bulletDir, weapon, shooter);
        this.bulletDir.multiply(bulletSpeed);

        ProjectileGun projGun = (ProjectileGun) weapon;
        this.projectile = this.shootProjectile(shooter, bulletLoc, bulletDir, projGun.getDamage());
        this.previousLocation = bulletLoc.clone();

        BulletManager.getInstance().registerBullet(this);
    }

    @Override
    public boolean move() {
        if (projectile.isDead())
            return false;

        this.distanceTravelled += projectile.getLocation().distance(previousLocation);
        this.previousLocation = projectile.getLocation();

        GameBulletTravelEvent event = new GameBulletTravelEvent(this);
        Bukkit.getPluginManager().callEvent(event);
        return true;
    }

    public Projectile shootProjectile(IGameEntity shooter, Location location, Vector direction, double projectileDamage) {
        World world = location.getWorld();
        if (world == null)
            return null;

        Projectile projectileEntity = (Projectile) world.spawnEntity(location, this.projectileType);
        projectileEntity.setVelocity(direction.clone().multiply(this.projectileSpeed));

        // NMS begin
        if (projectileEntity instanceof Snowball && this.projectileItem != null) {
            VersionMapper.changeProjectile(projectileEntity, this.projectileItem);
        }
        // NMS end
        else if (projectileEntity instanceof Fireball fireball) {
            fireball.setYield(0);
        }

        DataContainer dataContainer = new DataContainer(projectileEntity);
        dataContainer.setString("type", "projectile");
        dataContainer.setString("weapon-id", weapon.getWeapon().getId());

        projectileEntity.setShooter((ProjectileSource) shooter.getEntity());

        double damage = weapon.computeExtraDamage(shooter);
        dataContainer.setDouble("damage", damage);

        return projectileEntity;
    }

    @Override
    public Location getLocation() {
        return projectile.getLocation();
    }

    @Override
    public Vector getBulletDir() {
        return projectile.getVelocity();
    }

    public Projectile getProjectile() {
        return projectile;
    }
}
