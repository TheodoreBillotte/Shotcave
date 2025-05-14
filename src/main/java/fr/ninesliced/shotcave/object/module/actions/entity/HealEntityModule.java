package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class HealEntityModule extends GameAction {
    private DoubleResult heal;

    public HealEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        heal = section.getDouble("heal", 1);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameLivingEntity gameEntity;
        if (event instanceof GameEntityEvent entityEvent && entityEvent.getGameEntity() instanceof IGamePlayer player)
            gameEntity = player;
        else if (event instanceof GameBulletEvent bulletEvent && bulletEvent.getBullet().getShooter() instanceof IGameLivingEntity livingEntity)
            gameEntity = livingEntity;
        else
            return;

        gameEntity.addHealth(heal.get(variablesPackage));
    }
}
