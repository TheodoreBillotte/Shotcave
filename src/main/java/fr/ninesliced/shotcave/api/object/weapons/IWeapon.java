package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.IGameObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import fr.ninesliced.shotcave.tool.ItemLore;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.function.Predicate;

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

    ArrayList<String> getLore();
    ItemLore getItemLore();

    double getKnockback();
    double getAttackSpeed();
    double getSpeed();
    double getDamage();

    int getCooldown();

    ArrayList<Element> getElements();
    ArrayList<GameEffectParameters> getEffects();
    double getArmorDamageBoost(IGameLivingEntity shooter);

    DamageReason getMeleeDamageReason();
    IWeaponObject getWeaponObjectInstance(IGame game, ItemStack itemStack);


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    IWeaponObject build(IGame game);
    IWeaponObject build(IGame game, boolean hasToBeSaved);

}
