package fr.ninesliced.shotcave.object.weapon.projectile_gun;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletShootEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.object.weapon.Gun;
import fr.ninesliced.shotcave.object.weapon.bullet.ProjectileBullet;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.ItemBuilder;
import fr.ninesliced.shotcave.tool.VersionMapper;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class ProjectileGun extends Gun {
    private final ItemStack projectileItem;
    private final EntityType projectileType;
    private final double projectileSpeed;
    protected final double projectileDamage;

    public ProjectileGun(ConfigurationSection section) {
        super(section);

        if (section.contains("projectile.item")) {
            ItemBuilder itemBuilder = new ItemBuilder(section.getConfigurationSection("projectile.item"));
            this.projectileItem = itemBuilder.getItem();
        } else {
            this.projectileItem = null;
        }

//        this.projectileMaterial = Material.valueOf(section.getString("projectile-material", "SNOWBALL"));
//
        this.projectileType = EntityType.valueOf(section.getString("projectile.type", "SNOWBALL").toUpperCase());
        this.projectileSpeed = section.getDouble("projectile.speed", 2);
        this.projectileDamage = section.getDouble("damage", 0);
    }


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

    public Projectile shootProjectile(IGameEntity shooter, Location location, Vector direction, double projectileDamage) {
        World world = location.getWorld();
        if (world == null)
            return null;

        Projectile projectileEntity = (Projectile) world.spawnEntity(location, this.getProjectileType());
        projectileEntity.setVelocity(direction.clone().multiply(this.getProjectileSpeed()));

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
        dataContainer.setString("weapon-id", this.getId());

        projectileEntity.setShooter((ProjectileSource) shooter.getEntity());

        double damage = this.computeExtraDamage(shooter);
        dataContainer.setDouble("damage", damage);

        return projectileEntity;
    }

    public double getProjectileSpeed() {
        return projectileSpeed;
    }

    public EntityType getProjectileType() {
        return projectileType;
    }
}
