package fr.ninesliced.shotcave.api.object.chemistry;

import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;

public interface IGameReactionObject extends IModularObject {
    IGameConfigurableEntity getEntity();
    IGameEntity getSource();
    IGameReaction getReaction();
    String getElementBase();
    String getElementReactant();
}
