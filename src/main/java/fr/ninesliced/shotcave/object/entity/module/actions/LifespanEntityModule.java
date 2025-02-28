package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameAlly;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.object.entity.module.tools.CooldownTask;
import fr.ninesliced.shotcave.tool.EntityUtil;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.FloatingDisplay;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;
import org.bukkit.entity.Entity;
import org.joml.Vector2d;
import org.joml.Vector3d;

public class LifespanEntityModule extends GameEntityUpdateModule {
    private IntResult lifespan;

    public LifespanEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.lifespan = section.getInt("lifespan", 100);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        Entity entity = event.getGameEntity().getEntity();
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        entity.setTicksLived(1);
        Vector2d size = EntityUtil.getEntitySize(entity.getType());
        double height = (size == null ? 0 : size.y) + 0.25;

        int lifespan = this.lifespan.get(variablesPackage);

        if (gameEntity instanceof IGameAlly ally && ally.getSummoner() != null)
            lifespan += (int) (ArmorManager.getSummonLifeDuration(ally.getSummoner()) * lifespan / 100D);
        setLifespan(gameEntity, lifespan);

        FloatingDisplay.spawnFollowingText(gameEntity, new Vector3d(0, height, 0), getFormattedTimeLeft(gameEntity, 0), as ->
                as.setCustomName(getFormattedTimeLeft(gameEntity, entity.getTicksLived())));
        new CooldownTask(gameEntity::remove, lifespan);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }

    private String getFormattedTimeLeft(IGameConfigurableEntity entity, int ticks) {
        return String.format(Text.get("ui.time-left"), ((double) (getLifespan(entity) - ticks)) / 20f);
    }

    public int getLifespan() {
        return lifespan.get(new VariablesPackage());
    }

    public int getLifespan(IGameEntity entity) {
        return entity.getDataContainer().getInt("lifespan");
    }

    public void setLifespan(IGameEntity entity, int value) {
        entity.getDataContainer().setInt("lifespan", value);
    }
}
