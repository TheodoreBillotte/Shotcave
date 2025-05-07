package fr.ninesliced.shotcave.api.object.armor.set;

import fr.ninesliced.shotcave.object.armor.set.ArmorSetStep;

public interface IArmorSet {
    String getId();

    ArmorSetStep[] getStep();
    ArmorSetStep getDefaultStep();
    ArmorSetStep getStep(int step);
}
