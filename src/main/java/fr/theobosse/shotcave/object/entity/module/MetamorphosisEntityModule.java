package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tool.EntityUtil;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

public class MetamorphosisEntityModule extends GameEntityUpdateModule {

    private IMobConfig mob;
    private boolean spawnOnGround;
    private boolean isSpawnedImportant;

    public MetamorphosisEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.mob = MobConfigManager.getMobConfigStatic(section.getString("mob-id", "[mob-id]"));
        this.spawnOnGround = section.getBoolean("on-ground", false);
        this.isSpawnedImportant = section.getBoolean("is-important", false);

        if (mob == null) {
            throw new IllegalArgumentException("MetamorphosisEntityModule: mob-id is not valid for " + section.getCurrentPath());
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        Entity entity = gameEntity.getEntity();

        if (!(gameEntity instanceof IGameLivingEntity livingEntity))
            return;

        Location location = entity.getLocation();
        if (spawnOnGround)
            location = GameUtil.findLowestSolidBlock(entity.getLocation());

        if (!EntityUtil.canSpawn(mob.getEntityType(), location))
            return;

        gameEntity.remove();
        mob.spawn(location, gameEntity.getGame(), gameEntity.isBoss(), livingEntity, this.isSpawnedImportant);
    }
}
