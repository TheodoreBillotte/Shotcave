package fr.ninesliced.shotcave.api.object.armor.set;

import fr.ninesliced.shotcave.api.object.armor.IArmorStat;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;

public interface IArmorSetStep extends IModuleContainer, IArmorStat {
    PropertyWrapper getPropertyWrapper();
    IArmorSet getArmorSet();
    int getIndex();
}
