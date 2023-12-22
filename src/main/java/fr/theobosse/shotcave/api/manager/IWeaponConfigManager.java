package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;

public interface IWeaponConfigManager {

    boolean isWeapon(ItemStack itemStack);
    @Nullable
    IWeapon getWeapon(String id);
    @Nullable
    IWeapon getWeapon(IGameLivingEntity entity);
    @Nullable
    IWeapon getWeapon(ItemStack itemStack);
    @Nullable
    IDataContainer getWeaponData(IGameLivingEntity shooter);
    @Nullable
    IDataContainer getWeaponData(ItemStack itemStack);

}
