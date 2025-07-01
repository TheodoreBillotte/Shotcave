package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;
import java.util.Objects;

public class GameEffectListResult {

    private final List<IGameEffect> defaultvalue;
    private final List<GameEffectResult> effects;

    public GameEffectListResult(ConfigurationSection section, String key, List<IGameEffect> defaultValue) {
        this.defaultvalue = defaultValue;
        this.effects = section.getStringList(key).stream()
                .map(effect -> new GameEffectResult(effect, null))
                .toList();
    }

    public List<IGameEffect> get(VariablesPackage variablesPackage) {
        if (effects.isEmpty() && defaultvalue != null)
            return defaultvalue;
        return effects.stream()
                .map(effectResult -> effectResult.get(variablesPackage))
                .filter(Objects::nonNull)
                .toList();
    }

}
