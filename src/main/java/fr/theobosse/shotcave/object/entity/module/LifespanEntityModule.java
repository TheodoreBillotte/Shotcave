package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameAlly;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.tool.EntityUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.joml.Vector2d;
import org.joml.Vector3d;

public class LifespanEntityModule extends GameEntityUpdateModule {
    private int lifespan;

    public LifespanEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.lifespan = getSection().getInt("lifespan", 100);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        Entity entity = event.getGameEntity().getEntity();
        IGameEntity gameEntity = event.getGameEntity();
        entity.setTicksLived(1);
        Vector2d size = EntityUtil.getEntitySize(entity.getType());
        double height = (size == null ? 0 : size.y) + 0.25;

        if (event.getGameEntity() instanceof IGameAlly ally) {
            gameEntity.getDataContainer().setInt("lifespan", lifespan + (int) (ArmorManager.getSummonLifeDuration(ally.getSummoner().getLivingEntity()) * lifespan / 100D));
        } else {
            gameEntity.getDataContainer().setInt("lifespan", lifespan);
        }

        DisplayText.spawnFollowingText(entity, new Vector3d(0, height, 0), getFormattedTimeLeft(gameEntity, 0), as ->
                as.setCustomName(getFormattedTimeLeft(gameEntity, entity.getTicksLived())));
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (gameEntity.getEntity().getTicksLived() >= getLifespan(gameEntity))
            gameEntity.remove();
    }

    private String getFormattedTimeLeft(IGameEntity entity, int ticks) {
        return String.format(Text.get("ui.time-left"), ((double) (getLifespan(entity) - ticks)) / 20f);
    }

    public int getLifespan() {
        return lifespan;
    }

    public int getLifespan(IGameEntity entity) {
        return entity.getDataContainer().getInt("lifespan");
    }
}
