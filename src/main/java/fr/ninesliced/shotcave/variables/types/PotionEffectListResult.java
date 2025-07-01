package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PotionEffectListResult {
    private final List<PotionEffect> defaultvalue;
    private final List<PotionEffectResult> result;
    private final boolean cached;

    public PotionEffectListResult(ConfigurationSection section, String key, List<PotionEffect> defaultValue) {
        section = section.getConfigurationSection(key);
        this.defaultvalue = defaultValue;
        this.result = new ArrayList<>();
        if (section == null) {
            this.cached = true;
            return;
        }

        this.cached = false;
        for (String effect : section.getKeys(false))
            result.add(new PotionEffectResult(section, effect, null));
    }

    public List<PotionEffect> get(VariablesPackage variablesPackage) {
        if (cached)
            return defaultvalue;
        return result.stream().map(r -> r.get(variablesPackage)).filter(Objects::nonNull).toList();
    }
}
