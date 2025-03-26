package fr.ninesliced.shotcave.api.object;

import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.object.entity.module.IModuleContainer;
import fr.ninesliced.shotcave.object.Ricochet;
import fr.ninesliced.shotcave.object.armor.ArmorSlot;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public interface IArmor extends IModuleContainer {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    String getName();
    String getId();
    List<String> getLore();

    double getDefense();
    double getDefenseToughness();
    double getBulletDamage();
    double getSummonLifeDuration();
    double getMeleeDamage();
    double getCooldownReduction();
    double getAttackSpeed();
    double getMaxHealth();
    double getSpeed();
    double getReviveReduction();


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    ItemStack build();
    ConfigurationSection getSection();

    ArmorSlot getSlot();

    ArrayList<GameEffectParameters> getRevengeEffects();

    double getFaintBonusMillis();

    double getEffectDurationBonus();

    double getThornsPercentage();

    Ricochet getRevengeShock();
}
