package fr.theobosse.roguelike.objects.enemies.custom_entities;


import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_20_R1.CraftWorld;
import org.bukkit.event.entity.CreatureSpawnEvent;

// NMS begin
public class ClimblessSpider extends Spider
{
    // https://www.spigotmc.org/threads/preventing-spiders-from-climbing-walls.614759/#post-4625811
    public ClimblessSpider(EntityType<? extends Spider> entityType, Level world)
    {
        super(entityType, world);
    }

    public static org.bukkit.entity.Spider spawn(Location location) {
        assert ((CraftWorld) location.getWorld()) != null;
        Level world = ((CraftWorld) location.getWorld()).getHandle();

        ClimblessSpider spider = new ClimblessSpider(EntityType.SPIDER, world);
        spider.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        world.addFreshEntity(spider, CreatureSpawnEvent.SpawnReason.CUSTOM);

        return (org.bukkit.entity.Spider) spider.getBukkitEntity();
    }

    @Override
    public PathNavigation createNavigation(Level world)
    {
        return new GroundPathNavigation(this, world);
    }
}
// NMS end
