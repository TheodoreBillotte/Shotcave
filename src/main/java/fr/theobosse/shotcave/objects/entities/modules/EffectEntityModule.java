package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public class EffectEntityModule extends GameEntityModule {

    private final List<PotionEffect> effects = new ArrayList<>();

    public EffectEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();

        for (String effectName : section.getKeys(false)) {
            PotionEffectType type = PotionEffectType.getByName(effectName);
            if (type == null) continue;

            int power = section.getInt(effectName, 0);
            effects.add(new PotionEffect(type, Integer.MAX_VALUE, power, false, false, false));
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        if (effects.isEmpty() || !(event.getGameEntity().getEntity() instanceof LivingEntity entity))
            return;

        entity.addPotionEffects(effects);
    }
}
