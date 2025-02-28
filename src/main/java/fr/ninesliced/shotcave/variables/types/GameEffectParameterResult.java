package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class GameEffectParameterResult {
    private final GameEffectResult effect;
    private DoubleResult effectProbability;
    private IntResult effectDuration;
    private final GameEffectParameters defaultValue;
    private final boolean cached;

    public GameEffectParameterResult(ConfigurationSection section, String key, GameEffectParameters defaultValue) {
        this.defaultValue = defaultValue;
        this.effect = new GameEffectResult(key, defaultValue == null ? null : defaultValue.effect().getId());
        section = section.getConfigurationSection(key);
        if (section == null) {
            this.cached = true;
            return;
        }

        this.cached = false;
        this.effectDuration = new IntResult(section, "duration", defaultValue == null ? 20 : defaultValue.durationTicks());
        this.effectProbability = new DoubleResult(section, "probability", defaultValue == null ? 100 : defaultValue.probability());
    }

    public GameEffectParameters get(VariablesPackage variablesPackage) {
        if (cached)
            return defaultValue;
        return new GameEffectParameters(effect.get(variablesPackage), effectDuration.get(variablesPackage), effectProbability.get(variablesPackage));
    }
}
