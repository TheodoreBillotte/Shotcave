package fr.ninesliced.shotcave.api.object.chemistry;

import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.object.chemistry.ReactionReactant;

import java.util.List;

public interface IGameReaction extends IModuleContainer {
    String getId();
    List<ReactionReactant> getReactants();

    void trigger(IGameConfigurableEntity entity, IGameEntity source, String base, String reactant);
}
