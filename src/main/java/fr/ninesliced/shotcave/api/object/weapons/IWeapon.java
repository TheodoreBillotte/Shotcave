package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectParameter;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import fr.ninesliced.shotcave.tool.ItemLore;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface IWeapon extends IModuleContainer {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    ConfigurationSection getConfigSection();
    PropertyWrapper getProperties();

    String getId();
    String getName();
    String getDescription();
    String getCategory();

    List<String> getLore();
    ItemLore getItemLore();

    double getKnockback();
    double getAttackSpeed();
    double getSpeed();
    double getDamage();

    int getCooldown();

    List<String> getElements();
    List<GameEffectParameter> getEffects();
    double getArmorDamageBoost(IGameLivingEntity shooter);

    DamageReason getMeleeDamageReason();
    IWeaponObject getWeaponObjectInstance(IGame game, ItemStack itemStack);


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    IWeaponObject build(IGame game);
    IWeaponObject build(IGame game, boolean hasToBeSaved);

}
