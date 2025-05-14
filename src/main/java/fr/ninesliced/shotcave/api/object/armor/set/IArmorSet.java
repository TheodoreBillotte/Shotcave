package fr.ninesliced.shotcave.api.object.armor.set;

import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.object.armor.set.ArmorSetStep;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;

public interface IArmorSet extends IModuleContainer {
    String getId();

    ArmorSetStep[] getStep();
    ArmorSetStep getStep(int step);

    PropertyWrapper getPropertyWrapper();
}
