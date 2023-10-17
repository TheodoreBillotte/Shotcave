package fr.theobosse.shotcave.objects.entities.random_enemy_class;

import fr.theobosse.shotcave.configs.MobConfig;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Collection;

public class WitchEnemy extends MobConfig {
    public WitchEnemy(ConfigurationSection config) {
        super(config);
    }

    public Collection<PotionEffect> getRandomPotionEffects(Collection<PotionEffect> effects) {
        ArrayList<PotionEffect> newEffects = new ArrayList<>();

        for (PotionEffect effect: effects) {
            if (effect.getType().equals(PotionEffectType.POISON)) {
                newEffects.add(new PotionEffect(PotionEffectType.POISON, 20*10, 1));
            } else {
                newEffects.add(effect);
            }
        }

        return newEffects;
    }
}
