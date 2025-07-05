package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;
import fr.ninesliced.shotcave.api.object.chemistry.IGameReaction;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;

import java.util.List;

public interface IChemistryManager {
    List<IGameReaction> getReactions(String baseReactant, String outsideReactant);
    void applyReaction(IGameConfigurableEntity victim, IGameEntity source, String baseReactant, String outsideReactant);
    void applyReaction(IGameEffectObject effect);
    IGameEffect getEffect(String name);
}
