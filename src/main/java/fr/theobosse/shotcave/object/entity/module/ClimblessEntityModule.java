package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.custom.ClimblessSpiderEntity;
import fr.theobosse.shotcave.tool.VersionMapper;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class ClimblessEntityModule extends GameEntityUpdateModule {
    private boolean isActivated;

    public ClimblessEntityModule(ConfigurationSection section) {
        super(section);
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

    @Override
    public void onLoad() {
        this.isActivated = getSection().getBoolean("climbless", false);
    }
}
