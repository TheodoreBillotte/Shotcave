package fr.ninesliced.shotcave.api.chemistry;

import java.util.ArrayList;

/**
 * Represents a chemistry reaction between two elements.
 * For example, when petroleum receives fire, it causes an explosion.
 * @param baseReactant The element that is receiving another element
 * @param outsideReactant The element being received
 * @param consequences An ArrayList of the consequences of the reaction
 */
public record ChemistryReaction(Element baseReactant, Element outsideReactant, ArrayList<ReactionConsequence> consequences) {}
