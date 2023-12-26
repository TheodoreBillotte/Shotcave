package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.tools.ClimblessSpiderEntity;
import fr.theobosse.shotcave.tool.VersionMapper;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class ClimblessEntityModule extends GameEntityUpdateModule {
    private boolean isActivated;

    public ClimblessEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.isActivated = section.getBoolean("climbless", false);
    }

    public Entity getSpawnedEntity(EntityType type, Location location) {
        if (!isActivated || location.getWorld() == null)
            return null;

        Level world = VersionMapper.getNMSWorld(location.getWorld());
        net.minecraft.world.entity.EntityType<? extends Spider> et;

        if (type == EntityType.SPIDER)
            et = net.minecraft.world.entity.EntityType.SPIDER;
        else if (type == EntityType.CAVE_SPIDER)
            et = net.minecraft.world.entity.EntityType.CAVE_SPIDER;
        else return null;

        ClimblessSpiderEntity spider = new ClimblessSpiderEntity(et, world);
        spider.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        world.addFreshEntity(spider, CreatureSpawnEvent.SpawnReason.CUSTOM);
        spider.setClimbing(false);

        return spider.getBukkitEntity();
    }
}
