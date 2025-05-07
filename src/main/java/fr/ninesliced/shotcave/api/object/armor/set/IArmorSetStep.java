package fr.ninesliced.shotcave.api.object.armor.set;

import fr.ninesliced.shotcave.api.object.armor.IArmorStat;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;

public interface IArmorSetStep extends IModuleContainer, IArmorStat {
    IArmorSet getArmorSet();
    int getIndex();

    IArmorSetStepObject apply(IGamePlayer player);
}
