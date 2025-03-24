package fr.ninesliced.shotcave.object.entity.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Player;

public class BeeEntityModule extends GameEntityUpdateModule {
    private BooleanResult anger;
    private BooleanResult hive;
    private BooleanResult sting;
    private BooleanResult nectar;

    public BeeEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.anger = section.getBoolean("anger", true);
        this.hive = section.getBoolean("hive", false);
        this.sting = section.getBoolean("sting", true);
        this.nectar = section.getBoolean("nectar", true);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity gameEntity)) return;
        if (!(gameEntity.getEntity() instanceof Bee bee)) return;

        bee.setFlower(null);
        bee.setHive(null);

        if (anger.get(variablesPackage))
            bee.setAnger(Integer.MAX_VALUE);
        if (!hive.get(variablesPackage))
            bee.setCannotEnterHiveTicks(Integer.MAX_VALUE);
        bee.setHasStung(sting.get(variablesPackage));
        bee.setHasNectar(nectar.get(variablesPackage));
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {
        if (event.getTarget() instanceof Player) return;
        IGameLivingEntity entity = event.getGameLivingEntity();

        if (!(entity.getEntity() instanceof Bee bee)) return;
        bee.setTarget(GameUtil.getNearestAttackableAlly(entity.getEntity(), entity.getMobConfig().getRange()).getLivingEntity());
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        if (!(gameEntity.getEntity() instanceof Bee bee)) return;
        if (bee.getTarget() instanceof Player) return;
        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(bee, gameEntity.getMobConfig().getRange());
        if (target == null) return;

        bee.setTarget(target.getLivingEntity());
    }
}
