package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.api.object.entity.IMobConfig;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.bytebroth.shotcave.tool.EntityUtil;
import fr.bytebroth.shotcave.tool.GameUtil;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.BooleanResult;
import fr.bytebroth.shotcave.variables.types.MobConfigResult;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

public class MetamorphosisEntityModule extends GameEntityUpdateModule {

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
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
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
