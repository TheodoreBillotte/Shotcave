package fr.theobosse.roguelike.objects.weapons.summoner_gun;

import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftSnowball;
import org.bukkit.craftbukkit.v1_20_R1.inventory.CraftItemStack;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class SummonerGun extends Gun {
  public final Enemy mob;
  private final String subCategory;
  private final String mobName;
  private double range;
  private ItemStack projectileSprite;
  private double projectileSpeed;

  public SummonerGun(ConfigurationSection section) {
    super(section);
    this.mobName = section.getString("summon-mob", "Zombie");
    this.mob = Enemy.getEnemy(mobName);
    this.subCategory = section.getString("sub-category");
    if (subCategory == null)
      return;

    if (subCategory.equals("projectile")) {

      this.projectileSprite = new ItemStack(
          Material.valueOf(section.getString("projectile", "SNOWBALL")));
      this.projectileSpeed = section.getDouble("projectile-speed", 2);

    } else if (subCategory.equals("raycast")) {
      this.range = section.getDouble("range", 10);
    }

    if (mob == null) {
      DebugUtil.warning("SummonerGun.<init>: Invalid Mob name " + mobName);
    }
  }

  @Override
  public void initLore() {
    super.initLore();

    itemLore.add(Text.get("weapon.lore.ally.title"), 12); // 4cd
    itemLore.add(Text.format("weapon.lore.ally.damage", this.mob.getDamage()),
                 12);
    itemLore.add(
        Text.format("weapon.lore.ally.health", (int)this.mob.getLife()), 12);
    itemLore.add(Text.format("weapon.lore.ally.lifespan",
                             ((double)this.mob.getLifespan() / 20)),
                 12);
  }

  @Override
  public void shootBullet(LivingEntity shooter, Vector shootDirection) {
    Location eyeLocation = shooter.getEyeLocation();
    World world = shooter.getWorld();

    if (subCategory.equals("raycast")) {

      SummonerGun weapon = this;
      double range = weapon.getRange();

      RayTraceResult rayTraceResult = world.rayTrace(
          eyeLocation, shootDirection, range, FluidCollisionMode.NEVER, true,
          0.2,
          (e)
              -> ((new DataManager(e)).get("type", PersistentDataType.STRING) !=
                  null));

      Location spawnLocation;

      if (rayTraceResult != null && rayTraceResult.getHitBlockFace() != null) {
        Vector faceNormal = rayTraceResult.getHitBlockFace().getDirection();
        spawnLocation = rayTraceResult.getHitBlock()
                            .getLocation()
                            .add(faceNormal)
                            .add(new Vector(.5, 0, .5));
      } else {
        spawnLocation = eyeLocation.add(shootDirection.multiply(range));
      }

      Entity ally = mob.spawn(spawnLocation, shooter);
      if (ally instanceof Tameable tameable && shooter instanceof
                                                   AnimalTamer tamer) {
        tameable.setOwner(tamer);
      }

    } else if (subCategory.equals("projectile")) {

      Projectile projectileEntity =
          (Projectile)world.spawnEntity(eyeLocation, EntityType.SNOWBALL);
      assert projectileEntity instanceof Snowball;
      Snowball snowball = (Snowball)projectileEntity;
      snowball.setVelocity(shootDirection.clone().multiply(projectileSpeed));
      // snowball.setVisibleByDefault(false);

      // NMS begin
      CraftSnowball craftSnowball = (CraftSnowball)snowball;
      craftSnowball.getHandle().setItem(
          CraftItemStack.asNMSCopy(new ItemStack(projectileSprite)));
      // NMS end

      DataManager dataManager = new DataManager(projectileEntity);
      dataManager.setDouble("damage", getDamage());
      dataManager.setString("summon-mob", mobName);
      dataManager.setString("player-id", shooter.getUniqueId().toString());

      //            DisplayText.spawnFollowingText(projectileEntity, new
      //            Vector3d(0, -2, 0), "", (armorStand) ->
      //            {
      //                armorStand.getEquipment().setHelmet(projectileSprite);
      //                armorStand.setRotation(player.getLocation().getYaw(),
      //                player.getLocation().getPitch());
      //
      //            });
    }
  }

  public double getRange() { return range; }
}
