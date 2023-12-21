package fr.theobosse.shotcave.object;

import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.object.entity.IGameEnemy;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.manager.EntityManager;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.object.weapon.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.tool.LoggerUtil;
import net.minecraft.util.Tuple;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Ricochet {
    private final double damage;
    private final int ricochetNumber;
    private final double ricochetRange;
    private final double particleSpacing;
//    private final Particle particle; // TODO
    private final IWeapon weapon;

    public Ricochet(ConfigurationSection config) {
        this(config, null);
    }
    public Ricochet(ConfigurationSection config, IWeapon weapon) {
        this.weapon = weapon;

        this.ricochetNumber = config.getInt("number", 3);
        this.ricochetRange = config.getDouble("range", 3);

        this.particleSpacing = config.getDouble("particle-spacing", 0.1);
        if (weapon != null && !config.contains("damage"))
            this.damage = weapon.getDamage();
        else
            this.damage = config.getDouble("damage", 6);
    }

    public void spawn(@Nullable LivingEntity damager, @NotNull Damageable victim, Location hitLocation) {
        int maxDistIndex = 0;
        int numberOfElementsInList = 0;
        Tuple<Double, IGameEnemy>[] nearList = new Tuple[ricochetNumber];
        double range = ricochetRange;

        for (Entity nearbyEnt: victim.getNearbyEntities(range, range, range)) {
            IGameLivingEntity nearbyGameEnt = ShotcaveGameManager.getGameLivingEntityStatic(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGameEnemy) || !nearbyGameEnt.isAlive() || nearbyEnt == victim )
                continue;

            double distSqr = nearbyEnt.getLocation().distanceSquared(victim.getLocation());

            if (numberOfElementsInList < ricochetNumber){
                if (nearList[maxDistIndex] == null || distSqr > nearList[maxDistIndex].getA()){
                    maxDistIndex = numberOfElementsInList;
                }
                nearList[numberOfElementsInList] = new Tuple<>(distSqr , (IGameEnemy)nearbyGameEnt);
                numberOfElementsInList += 1;
            } else if (distSqr < nearList[maxDistIndex].getA()){
                nearList[maxDistIndex] = new Tuple<>(distSqr , (IGameEnemy)nearbyGameEnt);

                Double maxDist = 0D;
                for (int i = 0; i< ricochetNumber; i++){
                    if (maxDist <= nearList[maxDistIndex].getA()){
                        maxDist = nearList[maxDistIndex].getA();
                        maxDistIndex = i;
                    }
                }
            }
        }

        double damageVal = damage;
        if (weapon != null) {
            damageVal = weapon.computeExtraDamage(damager);
        }

        for (int i = 0 ; i<numberOfElementsInList-1 ; i++){

            LivingEntity victimHit = nearList[i].getB().getLivingEntity();
            LivingEntity ricocheVictim = nearList[i+1].getB().getLivingEntity();
            Location victimHitLocation = victimHit.getLocation();
            Vector vector = ricocheVictim.getLocation().add(0,ricocheVictim.getHeight()/3,0).subtract(victimHitLocation.add(0,victimHit.getHeight()/3,0)).toVector();
            double length = vector.length();
            Vector normalized = vector.normalize();

            nearList[i].getB().damage(damager, damageVal, DamageReason.RAYCAST, hitLocation);
            spawnParticlesLine(victimHitLocation.add(0,victimHit.getHeight()/3,0), normalized ,length);

        }

        if (numberOfElementsInList != 0){
            nearList[numberOfElementsInList-1].getB().damage(damager, damageVal, DamageReason.RAYCAST, hitLocation);

            LivingEntity victimHit = nearList[0].getB().getLivingEntity();
            Location victimHitLocation = victimHit.getLocation();
            Vector vector = victim.getLocation().add(0,victim.getHeight()/3,0).subtract(victimHitLocation.add(0,victimHit.getHeight()/3,0)).toVector();
            double length = vector.length();
            Vector normalized = vector.normalize();
            spawnParticlesLine(victimHitLocation.add(0,victimHit.getHeight()/3,0), normalized ,length);
        }
    }

    // FIXME /!\ Copied from RaycastGun
    public void spawnParticlesLine(Location startLoc, Vector direction, double maxDist) {
        spawnParticlesLine(startLoc, direction, maxDist, 0.0);
    }
    public void spawnParticlesLine(Location startLoc, Vector direction, double maxDist, double startDist) {
        Location loc = startLoc.clone();
        World world = loc.getWorld();
        if (world == null)
            return;
        Vector directionToAdd = direction.clone().multiply(particleSpacing);
        int iterations = 0;
        double m = startDist;
        while (m <= maxDist && iterations < 256) {
            loc.add(directionToAdd);
            world.spawnParticle(Particle.ELECTRIC_SPARK, loc, 1, 0, 0, 0, .01);
            m += particleSpacing;
        }
    }
}
