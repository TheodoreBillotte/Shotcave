package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.object.armor.Armor;
import fr.ninesliced.shotcave.object.armor.ArmorSlot;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

public interface IArmorManager {
    Armor getArmor(String id);

    List<Armor> getArmors();

    boolean isArmor(ItemStack itemStack);

    @Nullable
    Armor getHelmet(IGameLivingEntity entity);

    @Nullable
    Armor getChestplate(IGameLivingEntity entity);

    @Nullable
    Armor getLeggings(IGameLivingEntity entity);

    @Nullable
    Armor getBoots(IGameLivingEntity entity);

    @Nullable
    Armor getArmor(ItemStack itemStack);

    List<Armor> getFullArmor(IGameLivingEntity entity);

    List<Armor> getFullArmor(IGameEntity entity);

    double getBulletDamage(IGameLivingEntity entity);

    double getTotalDefense(IGameLivingEntity entity);

    double getTotalDefenseToughness(IGameLivingEntity entity);

    double getMeleeDamage(IGameLivingEntity entity);

    double getCooldownReduction(IGameLivingEntity entity);

    double getAttackSpeedIncrease(IGameLivingEntity entity);

    double getSummonLifeDuration(IGameLivingEntity entity);

    double getReviveReduction(IGameLivingEntity entity);

    double getFaintBonusMillis(IGameLivingEntity entity);

    double getEffectDurationBonus(IGameLivingEntity entity);

    double getThornsPercentage(IGameLivingEntity entity);

    ArmorSlot getArmorSlot(Material material);
}
