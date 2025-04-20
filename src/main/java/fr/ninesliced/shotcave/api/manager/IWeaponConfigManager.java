package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;

public interface IWeaponConfigManager {

    boolean isWeapon(ItemStack itemStack);
    @Nullable
    IWeapon getWeapon(String id);
    @Nullable
    IWeaponObject getWeapon(IGameLivingEntity entity);
    @Nullable
    IWeaponObject getWeapon(ItemStack itemStack);
    @Nullable
    IDataContainer getWeaponData(IGameLivingEntity shooter);
    @Nullable
    IDataContainer getWeaponData(ItemStack itemStack);

}
