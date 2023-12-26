package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.IntResult;
import net.minecraft.util.Tuple;
import org.bukkit.configuration.ConfigurationSection;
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
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (effects.isEmpty() || !(event.getGameEntity().getEntity() instanceof LivingEntity entity))
            return;

        if (effects.get(0) == null)
            entity.getActivePotionEffects().clear();
        else
            effects.forEach(effect ->
                    entity.addPotionEffect(new PotionEffect(effect.getA(), Integer.MAX_VALUE, effect.getB().get(variablesPackage), false, false, false)));
    }
}
