package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public class EffectEntityModule extends GameEntityModule {

    private final List<PotionEffect> effects = new ArrayList<>();

    public EffectEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        for (String effectName : section.getKeys(false)) {
            if (effectName.equalsIgnoreCase("clear")) {
                effects.clear();
                effects.add(null);
                break;
            }

            PotionEffectType type = PotionEffectType.getByName(effectName);
            if (type == null) continue;

            int power = section.getInt(effectName, 0);
            effects.add(new PotionEffect(type, Integer.MAX_VALUE, power, false, false, false));
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (effects.isEmpty() || !(event.getGameEntity().getEntity() instanceof LivingEntity entity))
            return;

        if (effects.get(0) == null)
            entity.getActivePotionEffects().clear();
        else
            entity.addPotionEffects(effects);
    }
}
