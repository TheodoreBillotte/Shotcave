package fr.bytebroth.shotcave.api.object;

import fr.bytebroth.shotcave.api.chemistry.GameEffectParameters;
import fr.bytebroth.shotcave.object.Ricochet;
import fr.bytebroth.shotcave.object.armor.ArmorSlot;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public interface IArmor {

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

    ArmorSlot getSlot();

    ArrayList<GameEffectParameters> getRevengeEffects();

    double getFaintBonusMillis();

    double getEffectDurationBonus();

    double getThornsPercentage();

    Ricochet getRevengeShock();
}
