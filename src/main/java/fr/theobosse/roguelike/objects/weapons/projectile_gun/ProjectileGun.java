package fr.theobosse.roguelike.objects.weapons.projectile_gun;

import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.tools.DataManager;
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
    private final EntityType projectile;
    private final double projectileSpeed;
    private final double projectileDamage;
    private final Material projectileMaterial;

    public ProjectileGun(ConfigurationSection section) {
        super(section);

        this.projectile = EntityType.valueOf(section.getString("projectile", "SNOWBALL"));
        this.projectileSpeed = section.getDouble("projectile-speed", 2);
        this.projectileDamage = section.getDouble("damage", 0);
        this.projectileMaterial = Material.valueOf(section.getString("projectile-material", "SNOWBALL"));
    }


    public void shootBullet(LivingEntity shooter, Vector direction) {
        shootBullet(shooter, direction, projectileMaterial , projectileDamage);
    }

    public Projectile shootBullet(LivingEntity shooter, Vector direction, Material projectileMaterial, double projectileDamage) {
        Location eyeLocation = shooter.getEyeLocation();
        World world = shooter.getWorld();

        Projectile projectileEntity = (Projectile) world.spawnEntity(eyeLocation, this.getProjectile());
        projectileEntity.setVelocity(direction.clone().multiply(this.getProjectileSpeed()));

        // NMS begin
        if (projectileEntity instanceof ThrowableProjectile) {
            CraftThrowableProjectile craftProjectile = (CraftThrowableProjectile) projectileEntity;
            craftProjectile.getHandle().setItem(CraftItemStack.asNMSCopy(new ItemStack(projectileMaterial)));
        }
        // NMS end
        else if (projectileEntity instanceof Fireball fireball) {
            fireball.setYield(0);
        }

        DataManager dataManager = new DataManager(projectileEntity);
        dataManager.setString("type", "projectile");
        dataManager.setString("weapon-id", this.getId());
        dataManager.setString("shooter-id", shooter.getUniqueId().toString());
        double damage;
        if (shooter instanceof Player) {
            damage = this.computeExtraDamage(shooter);
        }else{
            damage = projectileDamage;
        }
        dataManager.setDouble("damage", damage);

        return projectileEntity;
    }

    public double getProjectileSpeed() {
        return projectileSpeed;
    }

    public EntityType getProjectile() {
        return projectile;
    }
}
