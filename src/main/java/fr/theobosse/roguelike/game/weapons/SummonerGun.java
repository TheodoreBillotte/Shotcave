package fr.theobosse.roguelike.game.weapons;

import fr.theobosse.roguelike.game.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class SummonerGun extends Weapon {
    private final Enemy mob;
    private double range;
    private final String subCategory;
    private EntityType projectile;
    private double projectileSpeed;


    public SummonerGun(ConfigurationSection section) {
        super(section);
        this.mob = Enemy.getEnemy(section.getString("summon-mob", "GrosZombie"));
        this.subCategory = section.getString("sub-category");

        if (subCategory.equals("projectile")) {

            this.projectile = EntityType.fromName(section.getString("projectile", "ARROW"));
            this.projectileSpeed = section.getDouble("projectile-speed", 2);

        } else if(subCategory.equals("raycast")) {
            this.range = section.getDouble("range", 10);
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

            Location spawnLocation = player.getEyeLocation();

            if (rayTraceResult != null && rayTraceResult.getHitBlockFace() != null) {
                Vector faceNormal = rayTraceResult.getHitBlockFace().getDirection();
                Location hitLocation = rayTraceResult.getHitPosition().toLocation(world);
                Entity hitEntity = rayTraceResult.getHitEntity();

                spawnLocation = hitLocation.add(faceNormal.multiply(.2));
            } else {
                spawnLocation = eyeLocation.add(shootDirection.multiply(range));
            }

            mob.spawn(spawnLocation);
        } else if (subCategory.equals("projectile")){

            Projectile p = (Projectile) world.spawnEntity(eyeLocation, projectile);
            p.setVelocity(shootDirection.multiply(projectileSpeed));


        }

    }

    public double getRange() {
        return range;
    }

}
