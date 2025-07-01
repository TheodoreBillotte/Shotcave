package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectParameter;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GameEffectParameterListResult {
    private final List<GameEffectParameter> defaultvalue;
    private final List<GameEffectParameterResult> result;
    private final boolean cached;

    public GameEffectParameterListResult(ConfigurationSection section, String key, List<GameEffectParameter> defaultValue) {
        section = section.getConfigurationSection(key);
        this.defaultvalue = defaultValue;
        this.result = new ArrayList<>();
        if (section == null) {
            this.cached = true;
            return;
        }

        this.cached = false;
        for (String effect : section.getKeys(false))
            result.add(new GameEffectParameterResult(section, effect, null));
    }

    public List<GameEffectParameter> get(VariablesPackage variablesPackage) {
        if (cached)
            return defaultvalue;
        return result.stream().map(r -> r.get(variablesPackage)).filter(Objects::nonNull).toList();
    }
}
