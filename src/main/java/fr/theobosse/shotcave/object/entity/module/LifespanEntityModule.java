package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameAlly;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.tool.EntityUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.joml.Vector2d;
import org.joml.Vector3d;

public class LifespanEntityModule extends GameEntityUpdateModule {
    private int lifespan;

    public LifespanEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.lifespan = section.getInt("lifespan", 100);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        Entity entity = event.getGameEntity().getEntity();
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        entity.setTicksLived(1);
        Vector2d size = EntityUtil.getEntitySize(entity.getType());
        double height = (size == null ? 0 : size.y) + 0.25;

        if (gameEntity instanceof IGameAlly ally && ally.getSummoner() != null) {
            setLifespan(ally, lifespan + (int) (ArmorManager.getSummonLifeDuration(ally.getSummoner()) * lifespan / 100D));
        } else {
            setLifespan(event.getGameEntity(), lifespan);
        }

        DisplayText.spawnFollowingText(gameEntity, new Vector3d(0, height, 0), getFormattedTimeLeft(gameEntity, 0), as ->
                as.setCustomName(getFormattedTimeLeft(gameEntity, entity.getTicksLived())));
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity, VariablesPackage variablesPackage) {
        if (gameEntity.getEntity().getTicksLived() >= getLifespan(gameEntity))
            gameEntity.remove();
    }

    private String getFormattedTimeLeft(IGameConfigurableEntity entity, int ticks) {
        return String.format(Text.get("ui.time-left"), ((double) (getLifespan(entity) - ticks)) / 20f);
    }

    public int getLifespan() {
        return lifespan;
    }

    public int getLifespan(IGameEntity entity) {
        return entity.getDataContainer().getInt("lifespan");
    }

    public void setLifespan(IGameEntity entity, int value) {
        entity.getDataContainer().setInt("lifespan", value);
    }
}
