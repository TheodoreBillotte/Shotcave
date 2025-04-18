package fr.ninesliced.shotcave.object.weapon.projectile_gun;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Projectile;
import org.bukkit.util.Vector;

public class PotatoCannon extends ProjectileGun {


    private final int specialShotCount;
    private final Material specialShotMaterial;
    private final double specialShotDamage;

    public PotatoCannon(ConfigurationSection section) {
        super(section);
        this.specialShotCount = section.getInt("special-shot-count", 5);
        this.specialShotMaterial = Material.valueOf(section.getString("special-shot-material", "POISONOUS_POTATO").toUpperCase());
        this.specialShotDamage = section.getDouble("special-shot-damage", this.getDamage() * 3);
    }

    @Override
    public Projectile shootProjectile(IGameEntity shooter, Location location, Vector direction, double projectileDamage) {
        if (!(shooter instanceof IGameLivingEntity livingShooter))
            return super.shootProjectile(shooter, location, direction, projectileDamage);

        IDataContainer weaponDataContainer = WeaponConfigManager.getInstance().getWeaponData(livingShooter);
        if (weaponDataContainer == null){
            LoggerUtil.warning("PotatoCannon.shootProjectile: weaponDataManager is null");
            return super.shootProjectile(shooter, location, direction, projectileDamage);
        }

        if (!weaponDataContainer.containsDouble("special-shot-count")){
            LoggerUtil.warning("PotatoCannon.shootProjectile: special-shot-count not found");
        }

        if (weaponDataContainer.getDouble("special-shot-count") == specialShotCount){
            weaponDataContainer.setDouble("special-shot-count" , 1);
            //specialShotMaterial TODO
            return super.shootProjectile(shooter, location, direction, specialShotDamage);

        } else {
            weaponDataContainer.add("special-shot-count" , 1);
            return super.shootProjectile(shooter, location, direction, projectileDamage);
        }
    }

    @Override
    public IWeaponObject build(IGame game) {
        IWeaponObject itemStack = super.build(game);

        DataContainer dataContainer = new DataContainer(itemStack.getItem());
        dataContainer.setDouble("special-shot-count", 1);

        return itemStack;
    }

    public int getUniqueShotCount() {return specialShotCount;}
}
