package fr.theobosse.roguelike.objects.weapons.projectile_gun;

import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftThrowableProjectile;
import org.bukkit.craftbukkit.v1_20_R1.inventory.CraftItemStack;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrowableProjectile;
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


    public void shootBullet(Player player, Vector direction) { shootBullet(player, direction, projectileMaterial , projectileDamage);}

    public void shootBullet(Player player, Vector direction, Material projectileMaterial , Double projectileDamage) {
        Location eyeLocation = player.getEyeLocation();
        World world = player.getWorld();

        Projectile projectileEntity = (Projectile) world.spawnEntity(eyeLocation, this.getProjectile());
        projectileEntity.setVelocity(direction.clone().multiply(this.getProjectileSpeed()));

        // NMS begin
        if (projectileEntity instanceof ThrowableProjectile) {
            CraftThrowableProjectile craftProjectile = (CraftThrowableProjectile) projectileEntity;
            craftProjectile.getHandle().setItem(CraftItemStack.asNMSCopy(new ItemStack(projectileMaterial)));
        }
        // NMS end

        DataManager dataManager = new DataManager(projectileEntity);
        dataManager.setString("player-id", player.getUniqueId().toString());
        dataManager.setDouble("damage", projectileDamage);
    }

    public double getProjectileSpeed() {
        return projectileSpeed;
    }

    public EntityType getProjectile() {
        return projectile;
    }
}
