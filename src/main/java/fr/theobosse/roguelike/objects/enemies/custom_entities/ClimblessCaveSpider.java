package fr.theobosse.roguelike.objects.enemies.custom_entities;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_20_R1.CraftWorld;
import org.bukkit.event.entity.CreatureSpawnEvent;

// NMS begin
public class ClimblessCaveSpider extends CaveSpider {
  // https://www.spigotmc.org/threads/preventing-spiders-from-climbing-walls.614759/#post-4625811
  public ClimblessCaveSpider(EntityType<? extends CaveSpider> entityType,
                             Level world) {
    super(entityType, world);
  }

  public static org.bukkit.entity.CaveSpider spawn(Location location) {
    assert location.getWorld() != null;
    Level world = ((CraftWorld)location.getWorld()).getHandle();

    ClimblessCaveSpider spider =
        new ClimblessCaveSpider(EntityType.CAVE_SPIDER, world);
    spider.moveTo(location.getX(), location.getY(), location.getZ(),
                  location.getYaw(), location.getPitch());
    world.addFreshEntity(spider, CreatureSpawnEvent.SpawnReason.CUSTOM);

    return (org.bukkit.entity.CaveSpider)spider.getBukkitEntity();
  }

  @Override
  public PathNavigation createNavigation(Level world) {
    return new GroundPathNavigation(this, world);
  }

  //    @Override
  //    protected void registerGoals() {
  //        this.goalSelector.addGoal(1, new FloatGoal(this));
  //        this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
  //        this.goalSelector.addGoal(4, new SpiderAttackGoal(this));
  //        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this,
  //        0.8)); this.goalSelector.addGoal(6, new LookAtPlayerGoal(this,
  //        Player.class, 8.0F)); this.goalSelector.addGoal(6, new
  //        RandomLookAroundGoal(this)); this.targetSelector.addGoal(1, new
  //        HurtByTargetGoal(this, new Class[0]));
  //        this.targetSelector.addGoal(2, new SpiderTargetGoal(this,
  //        Player.class)); this.targetSelector.addGoal(3, new
  //        SpiderTargetGoal(this, IronGolem.class));
  //    }
}
// NMS end
