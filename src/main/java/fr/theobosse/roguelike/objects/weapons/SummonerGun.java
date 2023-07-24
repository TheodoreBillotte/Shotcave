package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class SummonerGun extends Gun {
    private final Enemy mob;
    private double range;
    private final String subCategory;
    private EntityType projectile;
    private double projectileSpeed;

    private final String mobName;


    public SummonerGun(ConfigurationSection section) {
        super(section);
        this.mobName = section.getString("summon-mob", "GrosZombie");
        this.mob = Enemy.getEnemy(mobName);
        this.subCategory = section.getString("sub-category");
        if (subCategory == null) return;

        if (subCategory.equals("projectile")) {

            this.projectile = EntityType.valueOf(section.getString("projectile", "ARROW"));
            this.projectileSpeed = section.getDouble("projectile-speed", 2);

        } else if(subCategory.equals("raycast")) {
            this.range = section.getDouble("range", 10);
        }

        if (mob == null) {
            DebugUtil.warning("SummonerGun.init: Invalid Mob name " + mobName);
        }

    }

    @Override
    public void shootBullet(Player player, Vector shootDirection) {
        Location eyeLocation = player.getEyeLocation();
        World world = player.getWorld();

        if(subCategory.equals("raycast")) {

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
                Location hitLocation = rayTraceResult.getHitPosition().toLocation(world);
                spawnLocation = hitLocation.add(faceNormal.multiply(.2));
            } else {
                spawnLocation = eyeLocation.add(shootDirection.multiply(range));
            }

            mob.spawn(spawnLocation);
        } else if (subCategory.equals("projectile")){

            Projectile projectileEntity = (Projectile) world.spawnEntity(eyeLocation, projectile);
            projectileEntity.setVelocity(shootDirection.multiply(projectileSpeed));

            DataManager dataManager = new DataManager(projectileEntity);
            dataManager.set("summon-mob", PersistentDataType.STRING, mobName);


        }

    }

    public double getRange() {
        return range;
    }

}
