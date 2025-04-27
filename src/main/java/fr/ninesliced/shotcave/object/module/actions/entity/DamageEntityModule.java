package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class DamageEntityModule extends GameAction {

    private DoubleResult damage;

    public DamageEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.damage = section.getDouble("damage", 1);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameLivingEntity livingEntity;

        if (event instanceof GameEntityEvent entityEvent && entityEvent.getGameEntity() instanceof IGameLivingEntity entity) {
            livingEntity = entity;
        } else if (event instanceof GameBulletEvent bulletEvent && bulletEvent.getBullet().getShooter() instanceof IGameLivingEntity entity) {
            livingEntity = entity;
        } else return;

        livingEntity.damage(null, damage.get(variablesPackage), DamageReason.UNKNOWN);
    }
}
