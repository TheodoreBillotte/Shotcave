package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.ui.DisplayText;
import net.minecraft.world.entity.projectile.EntityProjectileThrowable;
import org.bukkit.*;
import org.bukkit.block.data.type.Snow;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftSnowball;
import org.bukkit.craftbukkit.v1_20_R1.inventory.CraftItemStack;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.joml.Vector3d;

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
        if (subCategory == null) return;

        if (subCategory.equals("projectile")) {

            this.projectileSprite = new ItemStack(Material.valueOf(section.getString("projectile", "SNOWBALL")));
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

        itemLore.add("§b☻ Summoned ally:", 12); // 4cd
        itemLore.add("  §b☠ Damage: §a" + this.mob.getDamage() + " ❤", 12);
        itemLore.add("  §b❤ Health: §a" + (int) this.mob.getLife() + " ❤", 12);
        itemLore.add("  §b⌚ Lifespan: §a" + ((double) this.mob.getLifespan()/20) + "s", 12);
    }

    @Override
    public void shootBullet(Player player, Vector shootDirection) {
        Location eyeLocation = player.getEyeLocation();
        World world = player.getWorld();

        if (subCategory.equals("raycast")) {

            SummonerGun weapon = this;
            double range = weapon.getRange();

            RayTraceResult rayTraceResult = world.rayTrace(eyeLocation, shootDirection, range,
                    FluidCollisionMode.NEVER, true, 0.2, (e) -> (
                            (new DataManager(e)).get("type", PersistentDataType.STRING) != null
                    )
            );

            Location spawnLocation;

            if (rayTraceResult != null && rayTraceResult.getHitBlockFace() != null) {
                Vector faceNormal = rayTraceResult.getHitBlockFace().getDirection();
                spawnLocation = rayTraceResult.getHitBlock().getLocation().add(faceNormal).add(new Vector(.5, 0, .5));
            } else {
                spawnLocation = eyeLocation.add(shootDirection.multiply(range));
            }

            Entity ally = mob.spawn(spawnLocation, player);
            if (ally instanceof Tameable tameable) {
                tameable.setOwner(player);
            }

        } else if (subCategory.equals("projectile")) {

            Projectile projectileEntity = (Projectile) world.spawnEntity(eyeLocation, EntityType.SNOWBALL);
            assert projectileEntity instanceof Snowball;
            Snowball snowball = (Snowball) projectileEntity;
            snowball.setVelocity(shootDirection.clone().multiply(projectileSpeed));
            //snowball.setVisibleByDefault(false);

            // NMS begin
            CraftSnowball craftSnowball = (CraftSnowball) snowball;
                // 'a' is NSM for setItem here
            craftSnowball.getHandle().a(CraftItemStack.asNMSCopy(new ItemStack(projectileSprite)));
            // NMS end

            DataManager dataManager = new DataManager(projectileEntity);
            dataManager.setString("summon-mob", mobName);
            dataManager.setString("player-id", player.getUniqueId().toString());

            // Snowballs and items have the same hitboxes (0.25*0.25) so this should give the illusion that the projectile is the item
//            Item item = world.dropItem(eyeLocation.add(new Vector(2, 0, 0)), projectileSprite);
//            item.setVelocity(shootDirection.clone().multiply(projectileSpeed));
//            item.setPickupDelay(50000);

//            DisplayText.spawnFollowingText(projectileEntity, new Vector3d(0, -2, 0), "", (armorStand) ->
//            {
//                armorStand.getEquipment().setHelmet(projectileSprite);
//                armorStand.setRotation(player.getLocation().getYaw(), player.getLocation().getPitch());
//
//            });

        }

    }

    public double getRange() {
        return range;
    }

}
