package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.joml.Vector3f;

public class ParticleEntityModule extends GameEntityUpdateModule {
    private Particle particle;
    private Vector3f location;
    private Vector3f offset;
    private int extra;
    private int count;

    public ParticleEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        Particle particleValue;
        try {
            particleValue = Particle.valueOf(getSection().getString("type", "FLAME").toUpperCase());
        } catch (IllegalArgumentException e) {
            particleValue = null;
            LoggerUtil.warning("Invalid particle type: " + getSection().getString("type"));
        }

        this.particle = particleValue;
        this.count = getSection().getInt("count", 5);
        this.location = ConfigUtils.getVector3f(getSection().getConfigurationSection("location"));
        this.offset = ConfigUtils.getVector3f(getSection().getConfigurationSection("offset"));
        this.extra = getSection().getInt("extra", 0);
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity) {
        Entity entity = gameEntity.getEntity();
        if (particle == null || entity == null || !entity.isValid() || entity.getTicksLived() % 5 != 0)
            return;

        entity.getWorld().spawnParticle(
                particle,
                entity.getLocation().add(location.x, location.y, location.z),
                count,
                offset.x, offset.y, offset.z,
                extra
        );
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        Entity entity = event.getGameEntity().getEntity();
        if (particle == null || entity == null || !entity.isValid())
            return;

        entity.getWorld().spawnParticle(
                particle,
                entity.getLocation().add(location.x, location.y, location.z),
                count,
                offset.x, offset.y, offset.z,
                extra
        );
    }
}
