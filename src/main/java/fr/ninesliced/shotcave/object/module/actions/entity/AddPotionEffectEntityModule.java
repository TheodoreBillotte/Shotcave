package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import fr.ninesliced.shotcave.tool.Tuple;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;
import fr.ninesliced.shotcave.variables.types.PotionEffectListResult;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public class AddPotionEffectEntityModule extends GameAction {

    private PotionEffectListResult effectsResult;

    public AddPotionEffectEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.effectsResult = section.getPotionEffectList("");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity gameEntity = ModuleUtil.getEntityFromEvent(event);
        List<PotionEffect> effects = effectsResult.get(variablesPackage);

        if (!(gameEntity instanceof IGameLivingEntity livingEntity))
            return;

        effects.forEach(effect -> livingEntity.getLivingEntity().addPotionEffect(effect));
    }
}
