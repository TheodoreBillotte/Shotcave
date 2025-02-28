package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.chemistry.ChemistryReaction;
import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffect;
import fr.ninesliced.shotcave.api.chemistry.ReactionConsequence;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Consumer;

public interface IChemistryManager {
    ChemistryReaction getReaction(Element baseReactant, Element outsideReactant);
    ChemistryReaction getReaction(String baseReactantName, String outsideReactantName);
    ArrayList<ReactionConsequence> getConsequences(String baseReactantName, String outsideReactantName);
    ArrayList<ReactionConsequence> getConsequences(Element baseReactant, Element outsideReactant);
    GameEffect getEffect(String name);
    Element getElement(String elementId);
    ArrayList<Element> getElements(Collection<String> elementsList);
    ArrayList<Element> getElements(String... elementsList);

    void addReaction(ChemistryReaction reaction);
    void addReaction(Element baseReactant, Element outsideReactant, ArrayList<ReactionConsequence> consequences);

    void forAllReactions(Consumer<ChemistryReaction> function);
    void applyReaction(IGameConfigurableEntity gameEntity, Element baseReactant, Element outsideReactant);
}
