package fr.ninesliced.shotcave.api.object.armor;

import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSet;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.object.Ricochet;
import fr.ninesliced.shotcave.object.armor.ArmorSlot;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public interface IArmor extends IModuleContainer, IArmorStat {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    String getName();
    String getId();
    List<String> getLore();
    IArmorSet getArmorSet();

    PropertyWrapper getPropertyWrapper();
    ArmorSlot getSlot();


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    IArmorObject build(IGame game);
    ConfigurationSection getSection();
}
