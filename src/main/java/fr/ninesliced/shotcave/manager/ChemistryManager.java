package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.manager.IChemistryManager;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;
import fr.ninesliced.shotcave.api.object.chemistry.IGameReaction;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.object.chemistry.GameEffect;
import fr.ninesliced.shotcave.object.chemistry.GameReaction;
import fr.ninesliced.shotcave.object.chemistry.ReactionReactant;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.*;

public class ChemistryManager implements IChemistryManager {
    private static ChemistryManager instance;

    private final HashMap<String, HashMap<String, List<IGameReaction>>> reactions = new HashMap<>();
    private final HashMap<String, IGameEffect> effects = new HashMap<>();

    public static ChemistryManager getInstance() {
        if (instance == null)
            instance = new ChemistryManager();
        return instance;
    }

    public void load() {
        reactions.clear();
        effects.clear();

        loadReactions();
        loadEffects();
    }


    /////////////////////////////
    // REACTIONS
    /////////////////////////////

    private void loadReactions() {
        YamlConfiguration reactionsFile = Configs.getConfig("chemistry/reactions");
        if (reactionsFile == null) {
            LoggerUtil.warning("ChemistryManager.loadReactions: no chemistry/reactions.yml file found.");
            return;
        }

        for (String reactionId : reactionsFile.getKeys(false)) {
            ConfigurationSection reactionConfig = reactionsFile.getConfigurationSection(reactionId);
            if (reactionConfig == null) {
                LoggerUtil.warning("ChemistryManager.loadReactions: reaction " + reactionId + " is not a valid configuration section.");
                continue;
            }

            addReaction(new GameReaction(reactionConfig));
        }
    }

    private void addReaction(IGameReaction reaction) {
        List<ReactionReactant> reactants = reaction.getReactants();

        for (ReactionReactant reactant : reactants) {
            reactions.computeIfAbsent(reactant.base(), k -> new HashMap<>())
                    .computeIfAbsent(reactant.reactant(), k -> new ArrayList<>())
                    .add(reaction);

            if (reactant.reciprocal()) {
                reactions.computeIfAbsent(reactant.reactant(), k -> new HashMap<>())
                        .computeIfAbsent(reactant.base(), k -> new ArrayList<>())
                        .add(reaction);
            }
        }
    }

    public List<IGameReaction> getReactions(String baseReactant, String outsideReactant) {
        HashMap<String, List<IGameReaction>> reactionMap = reactions.get(baseReactant);
        if (reactionMap == null)
            return List.of();

        List<IGameReaction> reactionsList = reactionMap.get(outsideReactant);
        if (reactionsList == null)
            return List.of();
        return reactionsList;
    }

    public List<IGameReaction> getReactions() {
        AbstractSet<IGameReaction> allReactions = new HashSet<>();
        for (Map<String, List<IGameReaction>> map : reactions.values()) {
            for (List<IGameReaction> reactionList : map.values()) {
                allReactions.addAll(reactionList);
            }
        }
        return allReactions.stream().toList();
    }

    public void applyReaction(IGameConfigurableEntity victim, IGameEntity source, String baseReactant, String outsideReactant) {
        getReactions(baseReactant, outsideReactant).forEach(conseq -> conseq.trigger(victim, source, baseReactant, outsideReactant));
    }

    public void applyReaction(IGameEffectObject effect) {
        IGameLivingEntity entity = effect.getEntity();
        HashSet<String> elements = entity.getTotalElements();

        for (String element : effect.getEffect().getElements()) {
            for (Map.Entry<String, List<IGameReaction>> reactionEntry : reactions.getOrDefault(element, new HashMap<>()).entrySet()) {
                String reactant = reactionEntry.getKey();

                if (elements.contains(reactant)) {
                    for (IGameReaction reaction : reactionEntry.getValue()) {
                        reaction.trigger(entity, effect.getSource(), element, reactant);
                    }
                }
            }
        }
    }

    ///////////////////////////////////////
    // EFFECTS
    ///////////////////////////////////////

    private void loadEffects() {
        YamlConfiguration effectsFile = Configs.getConfig("chemistry/effects");
        if (effectsFile == null) {
            LoggerUtil.warning("ChemistryManager.loadEffects: no chemistry/effects.yml file found.");
            return;
        }

        for (String effectId : effectsFile.getKeys(false)) {
            ConfigurationSection effectConfig = effectsFile.getConfigurationSection(effectId);
            if (effectConfig == null) {
                LoggerUtil.warning("ChemistryManager.loadEffects: effect " + effectId + " is not a valid configuration section.");
                continue;
            }

            effects.put(effectId, new GameEffect(effectConfig));
        }
    }

    public IGameEffect getEffect(String name) {
        if (name == null || name.isEmpty())
            return null;
        return effects.get(name);
    }

    public List<IGameEffect> getEffects() {
        return new ArrayList<>(effects.values());
    }
}
