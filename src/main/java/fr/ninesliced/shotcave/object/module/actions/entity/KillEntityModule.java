package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DamageReasonResult;
import fr.ninesliced.shotcave.variables.types.GameEntityResult;
import fr.ninesliced.shotcave.variables.types.StringResult;

import java.util.UUID;

public class KillEntityModule extends GameAction {
    private GameEntityResult killer;
    private DamageReasonResult cause;

    public KillEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        if (section.contains("kill")) {
            this.killer = section.getGameEntity("kill", null);
            this.cause = section.getDamageReason("cause-does-not-exist", DamageReason.CUSTOM);
        } else {
            this.killer = section.getGameEntity("killer", null);
            this.cause = section.getDamageReason("cause", DamageReason.UNKNOWN);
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

        if (!(gameEntity instanceof IGameLivingEntity living))
            return;

        IGamePlayer killerEntity = (IGamePlayer) this.killer.get(event.getGame(), variablesPackage);

        living.kill(killerEntity, cause.get(variablesPackage));
    }
}
