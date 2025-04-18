package fr.ninesliced.shotcave.object.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameAlly;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Player;

public class BeeEntityModule extends GameAction implements IUpdateModule {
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
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof IGameLivingEntity gameEntity)) return;
        if (!(gameEntity.getEntity() instanceof Bee bee)) return;

        if (event instanceof GameEntitySpawnEvent)
            onSpawn(variablesPackage, bee);
        else if (event instanceof GameLivingEntityChangeTargetEvent entityEvent)
            onTargetChanged(entityEvent, bee, gameEntity.getMobConfig().getRange());
    }

    public void onSpawn(VariablesPackage variablesPackage, Bee bee) {
        bee.setFlower(null);
        bee.setHive(null);

        if (anger.get(variablesPackage))
            bee.setAnger(Integer.MAX_VALUE);
        if (!hive.get(variablesPackage))
            bee.setCannotEnterHiveTicks(Integer.MAX_VALUE);
        bee.setHasStung(sting.get(variablesPackage));
        bee.setHasNectar(nectar.get(variablesPackage));
    }

    private void onTargetChanged(GameLivingEntityChangeTargetEvent event, Bee bee, double range) {
        IGameEntity entity = GameManager.getInstance().getGameEntity(event.getTarget());
        if (entity instanceof IGameAlly)
            return;

        IGameAlly nearestAlly = GameUtil.getNearestAttackableAlly(bee.getLocation(), range);

        if (nearestAlly == null)
            return;

        bee.setTarget(nearestAlly.getLivingEntity());
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variables, IModularObject object) {
        if (!(object instanceof IGameConfigurableEntity gameEntity))
            return;

        if (!(gameEntity.getEntity() instanceof Bee bee))
            return;

        if (bee.getTarget() instanceof Player)
            return;

        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(bee.getLocation(), gameEntity.getMobConfig().getRange());
        if (target == null)
            return;

        bee.setTarget(target.getLivingEntity());
    }
}
