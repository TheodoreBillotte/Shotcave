package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.chemistry.*;
import fr.theobosse.shotcave.chemistry.consequences.ExplosionConsequence;
import fr.theobosse.shotcave.chemistry.effects.FrostEffect;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.function.Consumer;

public class ChemManager {
    // potential improvement for reactions: https://stackoverflow.com/questions/14677993/how-to-create-a-hashmap-with-two-keys-key-pair-value
    private static HashMap<Element, HashMap<Element, ChemistryReaction>> reactions;
    private static HashMap<String, Class<? extends ReactionConsequence>> reactionConsequenceClasses;
    private static HashMap<String, Element> elements;
    private static HashMap<String, GameEffect> effects;

    public static void load() {
        if (!loadElements()) return;
        loadReactionConsequences();
        if (!loadReactions()) return;
        if (!loadEffects()) return;
    }


    /////////////////////////////
    // REACTIONS
    /////////////////////////////

    private static boolean loadReactions() {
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

    private static void addReaction(ConfigurationSection reactionConfig) {
        String baseReactantName = reactionConfig.getString("base");
        String outsideReactantName = reactionConfig.getString("outside");

        ConfigurationSection consequenceConfig = reactionConfig.getConfigurationSection("consequence");
        if (consequenceConfig == null) {
            LoggerUtil.warning("ChemistryManager.loadReactions: consequence '" + reactionConfig.getName() + "' has no consequence.");
            return;
        }

        addReaction(
            getElement(baseReactantName), getElement(outsideReactantName),
            newReactionConsequence(
                consequenceConfig.getString("id"), consequenceConfig
            )
        );
    }

    public static void addReaction(ChemistryReaction reaction) {
        addReaction(reaction.baseReactant(), reaction.outsideReactant(), reaction.consequence());
    }

    public static void addReaction(Element baseReactant, Element outsideReactant, ReactionConsequence consequence) {
        if (baseReactant == null || outsideReactant == null)
            return;
        ChemistryReaction reaction = new ChemistryReaction(baseReactant, outsideReactant, consequence);
        reactions.get(baseReactant).put(outsideReactant, reaction);
    }

    public static ChemistryReaction getReaction(Element baseReactant, Element outsideReactant) {
        HashMap<Element, ChemistryReaction> reactionMap = reactions.get(baseReactant);
        if (reactionMap == null) return null;
        return reactionMap.get(outsideReactant);
    }

    public static ChemistryReaction getReaction(String baseReactantName, String outsideReactantName) {
        Element baseReactant = getElement(baseReactantName);
        Element outsideReactant = getElement(outsideReactantName);
        if (baseReactant == null || outsideReactant == null)
            return null;

        return getReaction(baseReactant, outsideReactant);
    }

    public static void forAllReactions(Consumer<ChemistryReaction> function) {
        for (HashMap<Element, ChemistryReaction> reactionMap : reactions.values()) {
            for (ChemistryReaction reaction : reactionMap.values()) {
                function.accept(reaction);
            }
        }
    }

    public static void applyReaction(IGameEntity gameEntity, Element baseReactant, Element outsideReactant) {
        ReactionConsequence consequence = getConsequence(baseReactant, outsideReactant);
        if (consequence == null)
            return;
        consequence.onReact(gameEntity);
    }

    ///////////////////////////////
    // CONSEQUENCES
    ///////////////////////////////


    public static ReactionConsequence getConsequence(String baseReactantName, String outsideReactantName) {
        Element baseReactant = getElement(baseReactantName);
        Element outsideReactant = getElement(outsideReactantName);
        if (baseReactant == null || outsideReactant == null)
            return null;
        return getConsequence(baseReactant, outsideReactant);
    }

    public static ReactionConsequence getConsequence(Element baseReactant, Element outsideReactant) {
        ChemistryReaction reaction = getReaction(baseReactant, outsideReactant);
        if (reaction == null)
            return null;

        return reaction.consequence();
    }

    public static ReactionConsequence newReactionConsequence(String consequenceId, ConfigurationSection config) {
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

    private static void loadReactionConsequences() {
        reactionConsequenceClasses = new HashMap<>();

        reactionConsequenceClasses.put("explosion", ExplosionConsequence.class);
    }

    ///////////////////////////////////////
    // EFFECTS
    ///////////////////////////////////////

    private static boolean loadEffects() {
        YamlConfiguration effectsFile = Configs.getConfig("chemistry/effects");
        if (effectsFile == null) {
            LoggerUtil.warning("ChemistryManager.loadEffects: no chemistry/effects.yml file found.");
            return false;
        }

        effects = new HashMap<>();
        effects.put("frost", new FrostEffect(effectsFile.getConfigurationSection("frost")));

        return true;
    }

    public static GameEffect getEffect(String name) {
        return effects.get(name);
    }

    public static ArrayList<GameEffectParameters> buildEffectParameterList(@Nullable ConfigurationSection effectsConfig) {
        if (effectsConfig == null)
            return new ArrayList<>();

        ArrayList<GameEffectParameters> effectsList = new ArrayList<>();
        for (String effectName: effectsConfig.getKeys(false)) {
            ConfigurationSection effectConfig = effectsConfig.getConfigurationSection(effectName);
            assert effectConfig != null;
            effectsList.add(new GameEffectParameters(getEffect(effectName), effectConfig.getInt("duration", 20)));
        }
        return effectsList;
    }

    ///////////////////////////////////////
    // ELEMENTS
    ///////////////////////////////////////

    private static boolean loadElements() {
        YamlConfiguration elementsFile = Configs.getConfig("chemistry/elements");

        if (elementsFile == null) {
            LoggerUtil.warning("ChemistryManager.loadElements: no chemistry/elements.yml file found.");
            return false;
        }

        elements = new HashMap<>();
        int elementId = 0;
        for (String elementName : elementsFile.getKeys(false)) {
            elements.put(elementName, new Element(elementId, elementName));
            elementId++;
        }
        return true;
    }

    public static Element getElement(String elementId) {
        return elements.get(elementId);
    }

    public static ArrayList<Element> getElements(Collection<String> elementsList) {
        ArrayList<Element> list = new ArrayList<>();
        for (String elementName: elementsList) {
            list.add(getElement(elementName));
        }
        return list;
    }

    public static ArrayList<Element> getElements(String... elementsList) {
        return getElements(Arrays.stream(elementsList).toList());
    }
}
