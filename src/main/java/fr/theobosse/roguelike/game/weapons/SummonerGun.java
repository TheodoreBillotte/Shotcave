package fr.theobosse.roguelike.game.weapons;

import fr.theobosse.roguelike.game.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class SummonerGun extends Weapon {
    private final Enemy mob;
    private double range;

    public SummonerGun(ConfigurationSection config) {
        super(config);

        this.mob = Enemy.getEnemy(config.getString("summon-mob", "GrosZombie"));
        this.range = config.getDouble("range", 10);
    }

    @Override
    public void shootBullet(Player player, Vector shootDirection) {
        Location eyeLocation = player.getEyeLocation();
        World world = player.getWorld();
        SummonerGun weapon = this;
        double range = weapon.getRange();

        RayTraceResult rayTraceResult = world.rayTrace(eyeLocation, shootDirection, range,
                FluidCollisionMode.NEVER, true, 0.2, (e) -> (
                        (new DataManager(e)).get("type", PersistentDataType.STRING) != null
                )
        );

        Location spawnLocation = player.getEyeLocation();

        if (rayTraceResult != null) {

            Vector faceNormal = rayTraceResult.getHitBlockFace().getDirection();
            Location hitLocation = rayTraceResult.getHitPosition().toLocation(world);
            Entity hitEntity =  rayTraceResult.getHitEntity();

            if (faceNormal != null) {
                spawnLocation = hitLocation.add(faceNormal.multiply(.2));

            } else if (hitEntity != null) {

                spawnLocation = hitEntity.getLocation().subtract(shootDirection.multiply(.2));
            }
        } else {
            spawnLocation = eyeLocation.add(shootDirection.multiply(range));
        }

        mob.spawn(spawnLocation);

    }

    public double getRange() {
        return range;
    }

}
