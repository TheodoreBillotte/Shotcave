package fr.theobosse.shotcave.objects.weapons.projectile_gun;

import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.objects.weapons.Gun;
import fr.theobosse.shotcave.tools.ItemBuilder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftThrowableProjectile;
import org.bukkit.craftbukkit.v1_20_R1.inventory.CraftItemStack;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class ProjectileGun extends Gun {
    private final ItemStack projectileItem;
    private final EntityType projectileType;
    private final double projectileSpeed;
    private final double projectileDamage;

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
        this.projectileType = EntityType.valueOf(section.getString("projectile.type", "SNOWBALL"));
        this.projectileSpeed = section.getDouble("projectile.speed", 2);
        this.projectileDamage = section.getDouble("damage", 0);
    }


    public void shootBullet(LivingEntity shooter, Vector direction) {
        shootProjectile(shooter, direction, projectileDamage);
    }

    protected Projectile shootProjectile(LivingEntity shooter, Vector direction, double projectileDamage) {
        Location eyeLocation = shooter.getEyeLocation();
        World world = shooter.getWorld();

        Projectile projectileEntity = (Projectile) world.spawnEntity(eyeLocation, this.getProjectileType());
        projectileEntity.setVelocity(direction.clone().multiply(this.getProjectileSpeed()));

        // NMS begin
        if (projectileEntity instanceof Snowball && this.projectileItem != null) {
            CraftThrowableProjectile craftProjectile = (CraftThrowableProjectile) projectileEntity;
            craftProjectile.getHandle().setItem(CraftItemStack.asNMSCopy(this.projectileItem));
        }
        // NMS end
        else if (projectileEntity instanceof Fireball fireball) {
            fireball.setYield(0);
        }

        DataContainer dataContainer = new DataContainer(projectileEntity);
        dataContainer.setString("type", "projectile");
        dataContainer.setString("weapon-id", this.getId());

        projectileEntity.setShooter(shooter);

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
