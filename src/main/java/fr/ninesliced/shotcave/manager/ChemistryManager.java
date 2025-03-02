package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.chemistry.*;
import fr.ninesliced.shotcave.api.manager.IChemistryManager;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.game.chemistry.consequences.ExplosionConsequence;
import fr.ninesliced.shotcave.game.chemistry.consequences.RemoveEffectsConsequence;
import fr.ninesliced.shotcave.game.chemistry.effect.BurnEffect;
import fr.ninesliced.shotcave.game.chemistry.effect.FrostEffect;
import fr.ninesliced.shotcave.game.chemistry.effect.PetroleumSoakEffect;
import fr.ninesliced.shotcave.game.chemistry.effect.PoisonEffect;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.function.Consumer;

public class ChemistryManager implements IChemistryManager {
    private static ChemistryManager instance;

    // potential improvement for reactions: https://stackoverflow.com/questions/14677993/how-to-create-a-hashmap-with-two-keys-key-pair-value
    private HashMap<Element, HashMap<Element, ChemistryReaction>> reactions;
    private HashMap<String, Class<? extends ReactionConsequence>> reactionConsequenceClasses;
    private HashMap<String, Element> elements;
    private HashMap<String, GameEffect> effects;

    public static ChemistryManager getInstance() {
        if (instance == null)
            instance = new ChemistryManager();
        return instance;
    }

    public void load() {
        if (!loadElements()) return;
        loadReactionConsequences();
        if (!loadReactions()) return;
        loadEffects();
    }


    /////////////////////////////
    // REACTIONS
    /////////////////////////////

    private boolean loadReactions() {
        YamlConfiguration reactionsFile = Configs.getConfig("chemistry/reactions");
        if (reactionsFile == null) {
            LoggerUtil.warning("ChemistryManager.loadReactions: no chemistry/reactions.yml file found.");
            return false;
        }

        reactions = new HashMap<>();
        for (Element element: elements.values()) {
            reactions.put(element, new HashMap<>());
        }

        for (String reactionId : reactionsFile.getKeys(false)) {
            ConfigurationSection reactionConfig = reactionsFile.getConfigurationSection(reactionId);
            assert reactionConfig != null;
            addReaction(reactionConfig);
        }
        return true;
    }

    private void addReaction(ConfigurationSection reactionConfig) {
        String baseReactantName = reactionConfig.getString("base");
        String outsideReactantName = reactionConfig.getString("outside");

        ConfigurationSection consequencesConfig = reactionConfig.getConfigurationSection("consequences");
        if (consequencesConfig == null) {
            LoggerUtil.warning("ChemistryManager.loadReactions: consequence '" + reactionConfig.getName() + "' has no consequences.");
            return;
        }

        Element baseElt = getElement(baseReactantName);
        Element outsideElt = getElement(outsideReactantName);
        ArrayList<ReactionConsequence> consequences = newReactionConsequenceList(consequencesConfig);

        addReaction(baseElt, outsideElt, consequences);
        if (reactionConfig.getBoolean("reciprocal", false)) {
            addReaction(outsideElt, baseElt, consequences);
        }
    }

    public void addReaction(ChemistryReaction reaction) {
        addReaction(reaction.baseReactant(), reaction.outsideReactant(), reaction.consequences());
    }

    public void addReaction(Element baseReactant, Element outsideReactant, ArrayList<ReactionConsequence> consequences) {
        if (baseReactant == null || outsideReactant == null)
            return;
        ChemistryReaction reaction = new ChemistryReaction(baseReactant, outsideReactant, consequences);
        reactions.get(baseReactant).put(outsideReactant, reaction);
    }

    public ChemistryReaction getReaction(Element baseReactant, Element outsideReactant) {
        HashMap<Element, ChemistryReaction> reactionMap = reactions.get(baseReactant);
        if (reactionMap == null) return null;
        return reactionMap.get(outsideReactant);
    }

    public ChemistryReaction getReaction(String baseReactantName, String outsideReactantName) {
        Element baseReactant = getElement(baseReactantName);
        Element outsideReactant = getElement(outsideReactantName);
        if (baseReactant == null || outsideReactant == null)
            return null;

        return getReaction(baseReactant, outsideReactant);
    }

    public void forAllReactions(Consumer<ChemistryReaction> function) {
        for (HashMap<Element, ChemistryReaction> reactionMap : reactions.values()) {
            for (ChemistryReaction reaction : reactionMap.values()) {
                function.accept(reaction);
            }
        }
    }

    public void applyReaction(IGameConfigurableEntity victim, Element baseReactant, Element outsideReactant) {
        ArrayList<ReactionConsequence> consequences = getConsequences(baseReactant, outsideReactant);
        if (consequences == null)
            return;
        consequences.forEach(conseq -> conseq.reactRandomly(victim));
    }

    ////////////////////
    /// CONSEQUENCES ///
    ////////////////////


    public ArrayList<ReactionConsequence> getConsequences(String baseReactantName, String outsideReactantName) {
        Element baseReactant = getElement(baseReactantName);
        Element outsideReactant = getElement(outsideReactantName);
        if (baseReactant == null || outsideReactant == null)
            return null;
        return getConsequences(baseReactant, outsideReactant);
    }

    public ArrayList<ReactionConsequence> getConsequences(Element baseReactant, Element outsideReactant) {
        ChemistryReaction reaction = getReaction(baseReactant, outsideReactant);
        if (reaction == null)
            return null;

        return reaction.consequences();
    }

    public ReactionConsequence newReactionConsequence(String consequenceId, ConfigurationSection config) {
        // TODO: this is almost copy-pasted from GameEntityModuleManager, find a way to abstract it?
        Class<? extends ReactionConsequence> consequence = reactionConsequenceClasses.get(consequenceId);
        if (consequence == null)
            return null;

        try {
            return consequence.getConstructor(ConfigurationSection.class).newInstance(config);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            e.fillInStackTrace();
            return null;
        }
    }

    public ArrayList<ReactionConsequence> newReactionConsequenceList(ConfigurationSection allConsequencesConfig) {
        ArrayList<ReactionConsequence> consequences = new ArrayList<>();
        for (String consequenceId: allConsequencesConfig.getKeys(false)) {
            ConfigurationSection consequenceConfig = allConsequencesConfig.getConfigurationSection(consequenceId);
            consequences.add(newReactionConsequence(consequenceId, consequenceConfig));
        }
        return consequences;
    }

    private void loadReactionConsequences() {
        reactionConsequenceClasses = new HashMap<>();

        reactionConsequenceClasses.put("explosion", ExplosionConsequence.class);
        reactionConsequenceClasses.put("remove-effects", RemoveEffectsConsequence.class);
    }

    ///////////////////////////////////////
    // EFFECTS
    ///////////////////////////////////////

    private boolean loadEffects() {
        YamlConfiguration effectsFile = Configs.getConfig("chemistry/effects");
        if (effectsFile == null) {
            LoggerUtil.warning("ChemistryManager.loadEffects: no chemistry/effects.yml file found.");
            return false;
        }

        effects = new HashMap<>();
        effects.put("frost", new FrostEffect(Shotcave.instance, effectsFile.getConfigurationSection("frost")));
        effects.put("burn", new BurnEffect(Shotcave.instance, effectsFile.getConfigurationSection("burn")));
        effects.put("petroleum-soak", new PetroleumSoakEffect(Shotcave.instance, effectsFile.getConfigurationSection("petroleum-soak")));
        effects.put("poison", new PoisonEffect(Shotcave.instance, effectsFile.getConfigurationSection("poison")));

        return true;
    }

    public GameEffect getEffect(String name) {
        return effects.get(name);
    }

    public ArrayList<GameEffectParameters> buildEffectParameterList(@Nullable ConfigurationSection effectsConfig) {
        if (effectsConfig == null)
            return new ArrayList<>();

        ArrayList<GameEffectParameters> effectsList = new ArrayList<>();
        for (String effectName: effectsConfig.getKeys(false)) {
            ConfigurationSection effectConfig = effectsConfig.getConfigurationSection(effectName);
            assert effectConfig != null;
            effectsList.add(new GameEffectParameters(
                    getEffect(effectName),
                    effectConfig.getInt("duration", 20),
                    effectConfig.getDouble("probability", 100.0) / 100.0
            ));
        }
        return effectsList;
    }

    ///////////////////////////////////////
    // ELEMENTS
    ///////////////////////////////////////

    private boolean loadElements() {
        YamlConfiguration elementsFile = Configs.getConfig("chemistry/elements");

        if (elementsFile == null) {
            LoggerUtil.warning("ChemistryManager.loadElements: no chemistry/elements.yml file found.");
            return false;
        }

        List<String> elementsSection = elementsFile.getStringList("elements");

        elements = new HashMap<>();
        int elementId = 0;
        for (String elementName: elementsSection) {
            elements.put(elementName, new Element(elementId, elementName));
            elementId++;
        }
        return true;
    }

    public Element getElement(String elementId) {
        return elements.get(elementId);
    }

    public ArrayList<Element> getElements(Collection<String> elementsList) {
        ArrayList<Element> list = new ArrayList<>();
        for (String elementName: elementsList) {
            list.add(getElement(elementName));
        }
        return list;
    }

    public ArrayList<Element> getElements(String... elementsList) {
        return getElements(Arrays.stream(elementsList).toList());
    }
}
