package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectParameter;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffect;

import javax.annotation.Nullable;

public class PotionEffectResult {

    private final PotionEffectTypeResult type;
    private final IntResult effectDuration;
    private final IntResult effectAmplifier;

    public PotionEffectResult(ConfigurationSection section, String key, @Nullable PotionEffect defaultValue) {
        this.type = new PotionEffectTypeResult(key, defaultValue == null ? null : defaultValue.getType());

        ConfigurationSection effectSection = section.getConfigurationSection(key);
        if (effectSection == null) {
            this.effectAmplifier = new IntResult(section, key, 0);
            this.effectDuration = new IntResult(Integer.MAX_VALUE);
            return;
        }

        this.effectDuration = new IntResult(effectSection, "duration", defaultValue == null ? Integer.MAX_VALUE : defaultValue.getDuration());
        this.effectAmplifier = new IntResult(effectSection, "amplifier", defaultValue == null ? 0 : defaultValue.getAmplifier());
    }

    public PotionEffect get(VariablesPackage variablesPackage) {
        int duration = effectDuration.get(variablesPackage);

        return new PotionEffect(
                type.get(variablesPackage),
                duration == Integer.MAX_VALUE ? Integer.MAX_VALUE : Math.max(1, duration) * 20,
                effectAmplifier.get(variablesPackage)
        );
    }
}
