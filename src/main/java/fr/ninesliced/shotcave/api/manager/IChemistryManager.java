package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.api.object.chemistry.IGameReaction;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;

import java.util.List;

public interface IChemistryManager {
    List<IGameReaction> getReactions(String baseReactant, String outsideReactant);
    void applyReaction(IGameConfigurableEntity victim, String baseReactant, String outsideReactant);
    IGameEffect getEffect(String name);
}
