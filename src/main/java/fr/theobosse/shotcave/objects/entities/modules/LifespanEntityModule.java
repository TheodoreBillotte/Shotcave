package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.ui.DisplayText;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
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
        entity.setTicksLived(1);

        DisplayText.spawnFollowingText(entity, new Vector3d(), getFormattedTimeLeft(0), (as) -> {
            as.setCustomName(getFormattedTimeLeft(entity.getTicksLived()));
            as.teleport(entity.getLocation());
        });
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (gameEntity.getEntity().getTicksLived() >= lifespan)
            gameEntity.remove();
    }

    private String getFormattedTimeLeft(int ticks) {
        return String.format("⌚ %.2fs", ((double) (lifespan - ticks)) / 20f);
    }

    public int getLifespan() {
        return lifespan;
    }
}
