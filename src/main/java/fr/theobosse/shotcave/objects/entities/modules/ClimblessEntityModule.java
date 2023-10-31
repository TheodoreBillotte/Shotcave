package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.objects.entities.modules.custom.ClimblessSpiderEntity;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.craftbukkit.v1_20_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftEntity;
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

        Level world = ((CraftWorld) location.getWorld()).getHandle();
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

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (!isActivated || gameEntity.getEntity().getTicksLived() % 10 != 0) return;
        Entity entity = gameEntity.getEntity();

        if (!(((CraftEntity) entity).getHandle() instanceof Spider spider))
            return;

        spider.setClimbing(false);
    }
}
