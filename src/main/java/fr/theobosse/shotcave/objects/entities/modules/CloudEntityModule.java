package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.objects.IDataContainer;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.EntityUtil;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

public class CloudEntityModule extends GameEntityUpdateModule {
    private final PotionEffect potionEffect;
    private final int cloudMaxSpawnDelay;
    private final Color cloudColor;
    private final int cloudDuration;
    private final double cloudRadius;
    private final int cloudDurationOnUse;
    private final boolean cloudIsSingleUse;
    private final double cloudRadiusOnUse;
    private final double radiusPerTick;

    public CloudEntityModule(ConfigurationSection section) {
        super(section);

        this.potionEffect = ConfigUtils.getPotionEffect(section.getConfigurationSection("effect"));
        this.cloudMaxSpawnDelay = section.getInt("spawn-delay", 20);
        this.cloudColor = ConfigUtils.getColor(section.getConfigurationSection("color"));
        this.cloudDuration = section.getInt("duration", 200);
        this.cloudRadius = section.getDouble("radius", 3);
        this.cloudDurationOnUse = section.getInt("duration-on-use", 20 * 5);
        this.cloudIsSingleUse = section.getBoolean("is-single-use", false);
        this.cloudRadiusOnUse = section.getDouble("radius-on-use", 0.5);
        this.radiusPerTick = section.getDouble("radius-per-tick", 0);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        IDataContainer dataManager = event.getGameEntity().getDataContainer();

        dataManager.setInt("spawn-delay", this.cloudMaxSpawnDelay);
        dataManager.setString("cloud-uuid", "[null]");
        dataManager.setBoolean("is-spawned", false);
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        IDataContainer dataManager = gameEntity.getDataContainer();
        Entity entity = gameEntity.getEntity();

        if (!(entity instanceof BlockDisplay display))
            return;

        if (!dataManager.getBoolean("is-spawned")) {
            dataManager.sub("spawn-delay", 1);
            entity.getWorld().spawnParticle(Particle.CRIT, entity.getLocation(), 30);

            if (dataManager.getInt("spawn-delay") <= 0) {
                AreaEffectCloud cloud = spawnAreaEffectCloud(display);
                dataManager.setBoolean("is-spawned", true);
                dataManager.setString("cloud-uuid", cloud.getUniqueId().toString());
            }
        }

        if (!dataManager.getString("cloud-uuid").equals("[null]")) {
            Entity cloudEnt = EntityUtil.getEntityFromDataManager(dataManager, "cloud-uuid");
            if (cloudEnt == null || cloudEnt.isDead())
                entity.remove();
        }
    }

    @NotNull
    protected AreaEffectCloud spawnAreaEffectCloud(BlockDisplay display) {
        return display.getWorld().spawn(display.getLocation(), AreaEffectCloud.class, (cld) -> {
            cld.setWaitTime(0);
            cld.addCustomEffect(this.potionEffect, false);
            cld.setRadius((float) this.cloudRadius);
            cld.setDuration(this.cloudDuration);
            if (this.cloudIsSingleUse)
                cld.setDurationOnUse(this.cloudDuration + 200);
            else
                cld.setDurationOnUse(this.cloudDurationOnUse);

            cld.setRadiusPerTick((float) this.radiusPerTick);
            cld.setRadiusOnUse((float) this.cloudRadiusOnUse);

            cld.setColor(this.cloudColor);
        });
    }
}
