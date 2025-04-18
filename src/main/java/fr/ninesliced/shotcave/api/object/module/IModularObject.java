package fr.ninesliced.shotcave.api.object.module;

import fr.ninesliced.shotcave.api.object.IGameObject;
import fr.ninesliced.shotcave.variables.ContextVariables;

public interface IModularObject extends IGameObject {
    ContextVariables getContextVariables();
    void setVariables(ContextVariables contextVariables, String id);
}
