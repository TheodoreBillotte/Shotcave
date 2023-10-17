package fr.theobosse.shotcave.objects.weapons.projectile_gun;

import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class PotatoCannon extends ProjectileGun {


    private final int specialShotCount;
    private final Material specialShotMaterial;
    private final double specialShotDamage;

    public PotatoCannon(ConfigurationSection section) {
        super(section);
        this.specialShotCount = section.getInt("special-shot-count", 5);
        this.specialShotMaterial = Material.valueOf(section.getString("special-shot-material", "POISONOUS_POTATO"));
        this.specialShotDamage = section.getDouble("special-shot-damage", this.getDamage() * 3);
    }
    @Override
    protected Projectile shootProjectile(LivingEntity shooter, Vector direction, Material projectileMaterial, double projectileDamage) {

        DataManager weaponDataManager = Weapon.getWeaponData(shooter);
        if (weaponDataManager == null){
            LoggerUtil.warning("PotatoCannon.shootProjectile: weaponDataManager is null");
            return super.shootProjectile(shooter, direction, projectileMaterial , projectileDamage);
        }

        if (!weaponDataManager.containsDouble("special-shot-count")){
            LoggerUtil.warning("PotatoCannon.shootProjectile: special-shot-count not found");
        }

        if (weaponDataManager.getDouble("special-shot-count") == specialShotCount){
            weaponDataManager.setDouble("special-shot-count" , 1);
            return super.shootProjectile(shooter, direction, specialShotMaterial, specialShotDamage);

        } else {
            weaponDataManager.add("special-shot-count" , 1);
            return super.shootProjectile(shooter, direction, projectileMaterial , projectileDamage);
        }
    }

    @Override
    public ItemStack build() {
        ItemStack itemStack = super.build();

        DataManager dataManager = new DataManager(itemStack);
        dataManager.setDouble("special-shot-count", 1);

        return itemStack;
    }

    public int getUniqueShotCount() {return specialShotCount;}
}
