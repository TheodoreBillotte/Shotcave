package fr.ninesliced.shotcave.api.object.chemistry;

import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;

public interface IGameReactionObject extends IModularObject {
    IGameConfigurableEntity getEntity();
    IGameReaction getReaction();
    String getElementBase();
    String getElementReactant();
}
