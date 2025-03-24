package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.tool.Tuple;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public class EffectEntityModule extends GameEntityModule {

    private final List<Tuple<PotionEffectType, IntResult>> effects = new ArrayList<>();

    public EffectEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        for (String effectName : section.getConfigurationSection().getKeys(false)) {
            if (effectName.equalsIgnoreCase("clear")) {
                effects.clear();
                effects.add(null);
                break;
            }

            PotionEffectType type = PotionEffectType.getByName(effectName);
            if (type == null) continue;

            effects.add(new Tuple<>(type, section.getInt(effectName, 0)));
        }
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (effects.isEmpty() || !(event.getGameEntity().getEntity() instanceof LivingEntity entity))
            return;

        if (effects.get(0) == null)
            entity.getActivePotionEffects().clear();
        else
            effects.forEach(effect ->
                    entity.addPotionEffect(new PotionEffect(effect.getA(), Integer.MAX_VALUE, effect.getB().get(variablesPackage), false, false, false)));
    }
}
