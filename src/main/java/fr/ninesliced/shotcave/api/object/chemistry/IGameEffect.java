package fr.ninesliced.shotcave.api.object.chemistry;

import fr.ninesliced.shotcave.api.object.module.IModuleContainer;

import java.util.List;

public interface IGameEffect extends IModuleContainer {
    String getId();
    int getInterval();
    List<String> getElements();
}
