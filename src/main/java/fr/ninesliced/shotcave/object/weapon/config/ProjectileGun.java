package fr.ninesliced.shotcave.object.weapon.config;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.object.weapon.object.ProjectileGunObject;
import fr.ninesliced.shotcave.tool.ItemBuilder;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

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

    public double getProjectileSpeed() {
        return projectileSpeed;
    }

    public EntityType getProjectileType() {
        return projectileType;
    }

    public ItemStack getProjectileItem() {
        return projectileItem;
    }

    @Override
    public IWeaponObject getWeaponObjectInstance(IGame game, ItemStack itemStack) {
        return new ProjectileGunObject(game, this, itemStack);
    }
}
