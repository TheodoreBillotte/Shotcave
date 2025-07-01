package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffectType;

import javax.annotation.Nullable;

public class PotionEffectTypeResult {
    private final StringResult rawValue;
    private final PotionEffectType defaultValue;

    public PotionEffectTypeResult(ConfigurationSection section, String key, @Nullable PotionEffectType defaultValue) {
        this.rawValue = new StringResult(section, key, defaultValue == null ? null : defaultValue.toString());
        this.defaultValue = defaultValue;
    }

    public PotionEffectTypeResult(String key, @Nullable PotionEffectType defaultValue) {
        this.rawValue = new StringResult(key, defaultValue == null ? null : defaultValue.toString());
        this.defaultValue = defaultValue;
    }

    public PotionEffectType get(VariablesPackage variablesPackage) {
        try {
            return GameUtil.getPotionEffectType(this.rawValue.get(variablesPackage));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
