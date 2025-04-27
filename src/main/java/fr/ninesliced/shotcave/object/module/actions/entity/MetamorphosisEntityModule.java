package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.tool.EntityUtil;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.MobConfigResult;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

public class MetamorphosisEntityModule extends GameAction {

    private MobConfigResult mob;
    private BooleanResult spawnOnGround;
    private BooleanResult isSpawnedImportant;

    public MetamorphosisEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.mob = section.getMobConfig("mob-id");
        this.spawnOnGround = section.getBoolean("on-ground", false);
        this.isSpawnedImportant = section.getBoolean("is-important", false);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity gameEntity;
        if (event instanceof GameEntityEvent entityEvent)
            gameEntity = entityEvent.getGameEntity();
        else if (event instanceof GameBulletEvent bulletEvent)
            gameEntity = bulletEvent.getBullet().getShooter();
        else return;

        Entity entity = gameEntity.getEntity();
        if (!(gameEntity instanceof IGameLivingEntity livingEntity))
            return;

        Location location = entity.getLocation();
        if (spawnOnGround.get(variablesPackage))
            location = GameUtil.findLowestSolidBlock(entity.getLocation());

        IMobConfig mob = this.mob.get(variablesPackage);
        if (!EntityUtil.canSpawn(mob.getEntityType(), location))
            return;

        gameEntity.remove();
        mob.spawn(location, gameEntity.getGame(), gameEntity.isBoss(), livingEntity, this.isSpawnedImportant.get(variablesPackage));
    }
}
