package fr.theobosse.shotcave.manager;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.chemistry.*;
import fr.theobosse.shotcave.api.manager.IChemistryManager;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.chemistry.GameEffect;
import fr.theobosse.shotcave.api.chemistry.ReactionConsequence;
import fr.theobosse.shotcave.game.chemistry.consequences.ExplosionConsequence;
import fr.theobosse.shotcave.game.chemistry.consequences.RemoveEffectsConsequence;
import fr.theobosse.shotcave.game.chemistry.effect.BurnEffect;
import fr.theobosse.shotcave.game.chemistry.effect.FrostEffect;
import fr.theobosse.shotcave.game.chemistry.effect.PetroleumSoakEffect;
import fr.theobosse.shotcave.game.chemistry.effect.PoisonEffect;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.function.Consumer;

public class ChemistryManager implements IChemistryManager {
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
            addReactionStatic(reactionConfig);
        }
        return true;
    }

    private static void addReactionStatic(ConfigurationSection reactionConfig) {
        String baseReactantName = reactionConfig.getString("base");
        String outsideReactantName = reactionConfig.getString("outside");

        ConfigurationSection consequencesConfig = reactionConfig.getConfigurationSection("consequences");
        if (consequencesConfig == null) {
            LoggerUtil.warning("ChemistryManager.loadReactions: consequence '" + reactionConfig.getName() + "' has no consequences.");
            return;
        }

        Element baseElt = getElementStatic(baseReactantName);
        Element outsideElt = getElementStatic(outsideReactantName);
        ArrayList<ReactionConsequence> consequences = newReactionConsequenceList(consequencesConfig);

        addReactionStatic(baseElt, outsideElt, consequences);
        if (reactionConfig.getBoolean("reciprocal", false)) {
            addReactionStatic(outsideElt, baseElt, consequences);
        }
    }

    public static void addReactionStatic(ChemistryReaction reaction) {
        addReactionStatic(reaction.baseReactant(), reaction.outsideReactant(), reaction.consequences());
    }

    public static void addReactionStatic(Element baseReactant, Element outsideReactant, ArrayList<ReactionConsequence> consequences) {
        if (baseReactant == null || outsideReactant == null)
            return;
        ChemistryReaction reaction = new ChemistryReaction(baseReactant, outsideReactant, consequences);
        reactions.get(baseReactant).put(outsideReactant, reaction);
    }

    public static ChemistryReaction getReactionStatic(Element baseReactant, Element outsideReactant) {
        HashMap<Element, ChemistryReaction> reactionMap = reactions.get(baseReactant);
        if (reactionMap == null) return null;
        return reactionMap.get(outsideReactant);
    }

    public static ChemistryReaction getReactionStatic(String baseReactantName, String outsideReactantName) {
        Element baseReactant = getElementStatic(baseReactantName);
        Element outsideReactant = getElementStatic(outsideReactantName);
        if (baseReactant == null || outsideReactant == null)
            return null;

        return getReactionStatic(baseReactant, outsideReactant);
    }

    public static void forAllReactionsStatic(Consumer<ChemistryReaction> function) {
        for (HashMap<Element, ChemistryReaction> reactionMap : reactions.values()) {
            for (ChemistryReaction reaction : reactionMap.values()) {
                function.accept(reaction);
            }
        }
    }

    public static void applyReactionStatic(IGameConfigurableEntity victim, Element baseReactant, Element outsideReactant) {
        ArrayList<ReactionConsequence> consequences = getConsequencesStatic(baseReactant, outsideReactant);
        if (consequences == null)
            return;
        consequences.forEach((conseq) -> conseq.onReact(victim));
    }

    ///////////////////////////////
    // CONSEQUENCES
    ///////////////////////////////


    public static ArrayList<ReactionConsequence> getConsequencesStatic(String baseReactantName, String outsideReactantName) {
        Element baseReactant = getElementStatic(baseReactantName);
        Element outsideReactant = getElementStatic(outsideReactantName);
        if (baseReactant == null || outsideReactant == null)
            return null;
        return getConsequencesStatic(baseReactant, outsideReactant);
    }

    public static ArrayList<ReactionConsequence> getConsequencesStatic(Element baseReactant, Element outsideReactant) {
        ChemistryReaction reaction = getReactionStatic(baseReactant, outsideReactant);
        if (reaction == null)
            return null;

        return reaction.consequences();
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

    public static ArrayList<ReactionConsequence> newReactionConsequenceList(ConfigurationSection allConsequencesConfig) {
        ArrayList<ReactionConsequence> consequences = new ArrayList<>();
        for (String consequenceId: allConsequencesConfig.getKeys(false)) {
            ConfigurationSection consequenceConfig = allConsequencesConfig.getConfigurationSection(consequenceId);
            consequences.add(newReactionConsequence(consequenceId, consequenceConfig));
        }
        return consequences;
    }

    private static void loadReactionConsequences() {
        reactionConsequenceClasses = new HashMap<>();

        reactionConsequenceClasses.put("explosion", ExplosionConsequence.class);
        reactionConsequenceClasses.put("remove-effects", RemoveEffectsConsequence.class);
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
        effects.put("frost", new FrostEffect(Shotcave.instance, effectsFile.getConfigurationSection("frost")));
        effects.put("burn", new BurnEffect(Shotcave.instance, effectsFile.getConfigurationSection("burn")));
        effects.put("petroleum-soak", new PetroleumSoakEffect(Shotcave.instance, effectsFile.getConfigurationSection("petroleum-soak")));
        effects.put("poison", new PoisonEffect(Shotcave.instance, effectsFile.getConfigurationSection("poison")));

        return true;
    }

    public static GameEffect getEffectStatic(String name) {
        return effects.get(name);
    }

    public static ArrayList<GameEffectParameters> buildEffectParameterList(@Nullable ConfigurationSection effectsConfig) {
        if (effectsConfig == null)
            return new ArrayList<>();

        ArrayList<GameEffectParameters> effectsList = new ArrayList<>();
        for (String effectName: effectsConfig.getKeys(false)) {
            ConfigurationSection effectConfig = effectsConfig.getConfigurationSection(effectName);
            assert effectConfig != null;
            effectsList.add(new GameEffectParameters(
                    getEffectStatic(effectName),
                    effectConfig.getInt("duration", 20),
                    effectConfig.getDouble("probability", 100.0) / 100.0
            ));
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

        List<String> elementsSection = elementsFile.getStringList("elements");

        elements = new HashMap<>();
        int elementId = 0;
        for (String elementName: elementsSection) {
            elements.put(elementName, new Element(elementId, elementName));
            elementId++;
        }
        return true;
    }

    public static Element getElementStatic(String elementId) {
        return elements.get(elementId);
    }

    public static ArrayList<Element> getElementsStatic(Collection<String> elementsList) {
        ArrayList<Element> list = new ArrayList<>();
        for (String elementName: elementsList) {
            list.add(getElementStatic(elementName));
        }
        return list;
    }

    public static ArrayList<Element> getElementsStatic(String... elementsList) {
        return getElementsStatic(Arrays.stream(elementsList).toList());
    }

    @Override
    public ChemistryReaction getReaction(Element baseReactant, Element outsideReactant) {
        return ChemistryManager.getReactionStatic(baseReactant, outsideReactant);
    }

    @Override
    public ChemistryReaction getReaction(String baseReactantName, String outsideReactantName) {
        return ChemistryManager.getReactionStatic(baseReactantName, outsideReactantName);
    }

    @Override
    public ArrayList<ReactionConsequence> getConsequences(String baseReactantName, String outsideReactantName) {
        return ChemistryManager.getConsequencesStatic(baseReactantName, outsideReactantName);
    }

    @Override
    public ArrayList<ReactionConsequence> getConsequences(Element baseReactant, Element outsideReactant) {
        return ChemistryManager.getConsequencesStatic(baseReactant, outsideReactant);
    }

    @Override
    public GameEffect getEffect(String name) {
        return ChemistryManager.getEffectStatic(name);
    }

    @Override
    public Element getElement(String elementId) {
        return ChemistryManager.getElementStatic(elementId);
    }

    @Override
    public ArrayList<Element> getElements(Collection<String> elementsList) {
        return ChemistryManager.getElementsStatic(elementsList);
    }

    @Override
    public ArrayList<Element> getElements(String... elementsList) {
        return ChemistryManager.getElementsStatic(elementsList);
    }

    @Override
    public void addReaction(ChemistryReaction reaction) {
        ChemistryManager.addReactionStatic(reaction);
    }

    @Override
    public void addReaction(Element baseReactant, Element outsideReactant, ArrayList<ReactionConsequence> consequences) {
        ChemistryManager.addReactionStatic(baseReactant, outsideReactant, consequences);
    }

    @Override
    public void forAllReactions(Consumer<ChemistryReaction> function) {
        ChemistryManager.forAllReactionsStatic(function);
    }

    @Override
    public void applyReaction(IGameConfigurableEntity gameEntity, Element baseReactant, Element outsideReactant) {
        ChemistryManager.applyReactionStatic(gameEntity, baseReactant, outsideReactant);
    }
}
