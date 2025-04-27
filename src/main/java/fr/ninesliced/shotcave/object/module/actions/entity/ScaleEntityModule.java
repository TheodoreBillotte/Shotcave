package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class ScaleEntityModule extends GameAction {

    private DoubleResult scale;

    public ScaleEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext context = getSection();

        scale = context.getDouble("scale", 1.0);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity gameEntity;
        if (event instanceof GameEntityEvent entityEvent)
            gameEntity = entityEvent.getGameEntity();
        else if (event instanceof GameBulletEvent bulletEvent)
            gameEntity = bulletEvent.getBullet().getShooter();
        else return;

        if (!(gameEntity instanceof IGameLivingEntity livingEntity))
            return;

        livingEntity.setScale(scale.get(variablesPackage));
    }
}
