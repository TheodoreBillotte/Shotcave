package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.Explosion;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.DoubleResult;
import fr.ninesliced.shotcave.variables.types.GameEffectParameterListResult;
import fr.ninesliced.shotcave.variables.types.GameEntityResult;

public class ExplosionEntityModule extends GameAction {
    private DoubleResult range;
    private DoubleResult damage;
    private GameEffectParameterListResult effects;
    private BooleanResult playerFriendly;
    private GameEntityResult source;

    public ExplosionEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.range = section.getDouble("range", 5.0);
        this.damage = section.getDouble("damage", 15.0);
        this.playerFriendly = section.getBoolean("player-friendly", true);
        this.effects = section.getGameEffectParameterList("effects");
        this.source = section.getGameEntity("source");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity entity;
        if (event instanceof GameEntityEvent entityEvent)
            entity = entityEvent.getGameEntity();
        else if (event instanceof GameBulletEvent bulletEvent)
            entity = bulletEvent.getBullet().getShooter();
        else return;

        Explosion explosion = new Explosion(
                event.getGame(),
                entity.getEntity().getLocation(),
                source.get(event.getGame(), variablesPackage),
                range.get(variablesPackage),
                damage.get(variablesPackage),
                playerFriendly.get(variablesPackage),
                effects.get(variablesPackage)
        );
        explosion.spawn();
    }
}
