package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PotionEffectTypeListResult {
    private final List<PotionEffectType> defaultvalue;
    private final List<PotionEffectTypeResult> result;
    private final boolean cached;

    public PotionEffectTypeListResult(ConfigurationSection section, String key, List<PotionEffectType> defaultValue) {
        section = section.getConfigurationSection(key);
        this.defaultvalue = defaultValue;
        this.result = new ArrayList<>();
        if (section == null) {
            this.cached = true;
            return;
        }

        this.cached = false;
        for (String effect : section.getKeys(false))
            result.add(new PotionEffectTypeResult(section, effect, null));
    }

    public List<PotionEffectType> get(VariablesPackage variablesPackage) {
        if (cached)
            return defaultvalue;
        return result.stream().map(r -> r.get(variablesPackage)).filter(Objects::nonNull).toList();
    }
}
