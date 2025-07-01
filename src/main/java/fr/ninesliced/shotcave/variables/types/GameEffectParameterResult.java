package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectParameter;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class GameEffectParameterResult {
    private final GameEffectResult effect;
    private final IntResult effectDuration;

    public GameEffectParameterResult(ConfigurationSection section, String key, GameEffectParameter defaultValue) {
        this.effect = new GameEffectResult(key, defaultValue == null ? null : defaultValue.effect().getId());
        this.effectDuration = new IntResult(section, key, defaultValue == null ? Integer.MAX_VALUE : defaultValue.duration());
    }

    public GameEffectParameter get(VariablesPackage variablesPackage) {
        return new GameEffectParameter(effect.get(variablesPackage), effectDuration.get(variablesPackage));
    }
}
