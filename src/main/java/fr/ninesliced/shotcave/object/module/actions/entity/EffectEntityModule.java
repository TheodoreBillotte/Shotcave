package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.tool.Tuple;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public class EffectEntityModule extends GameAction {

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

            PotionEffectType type = GameUtil.getPotionEffectType(effectName);
            if (type == null) continue;

            effects.add(new Tuple<>(type, section.getInt(effectName, 0)));
        }
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity gameEntity;
        if (event instanceof GameEntityEvent entityEvent)
            gameEntity = entityEvent.getGameEntity();
        else if (event instanceof GameBulletEvent bulletEvent)
            gameEntity = bulletEvent.getBullet().getShooter();
        else return;

        if (effects.isEmpty() || !(gameEntity.getEntity() instanceof LivingEntity entity))
            return;

        if (effects.getFirst() == null) {
            entity.getActivePotionEffects().clear();
        } else {
            effects.forEach(effect -> entity.addPotionEffect(
                    new PotionEffect(effect.getA(), Integer.MAX_VALUE, effect.getB().get(variablesPackage), false, false, false)
            ));
        }
    }
}
