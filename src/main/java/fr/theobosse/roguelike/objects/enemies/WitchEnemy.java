package fr.theobosse.roguelike.objects.enemies;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Collection;

public class WitchEnemy extends Enemy {
    public WitchEnemy(ConfigurationSection config) {
        super(config);
    }

    public Collection<PotionEffect> getCustomPotionEffect(Collection<PotionEffect> effects) {
        ArrayList<PotionEffect> newEffects = new ArrayList<>();
        newEffects.add(new PotionEffect(PotionEffectType.JUMP, 20*10, 4));
        return newEffects;

//        for (PotionEffect effect: effects) {
//            if (effect.getType().equals(PotionEffectType.POISON)) {
//                newEffects.add(new PotionEffect(PotionEffectType.POISON, 20*10, 1));
//            } else {
//                newEffects.add(effect);
//            }
//        }
//
//        return newEffects;
    }
}
