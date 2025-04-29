package fr.ninesliced.shotcave.object;

import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.object.entity.IGameEnemy;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.Tuple;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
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
    private final IWeaponObject weapon;
    private final boolean excludeSource;
//    private record NearbyEntity(double distSq) {};

    public Ricochet(ConfigurationSection config) {
        this(config, null);
    }
    public Ricochet(@NotNull ConfigurationSection config, IWeaponObject weapon) {
        this.weapon = weapon;

        this.ricochetNumber = config.getInt("number", 3);
        this.ricochetRange = config.getDouble("range", 3);

        this.particleSpacing = config.getDouble("particle-spacing", 0.1);
        if (weapon != null)
            this.damage = weapon.getDamage();
        else
            this.damage = config.getDouble("damage", 6);

        this.excludeSource = config.getBoolean("exclude-source", false);
    }

    public Ricochet(IWeaponObject weapon, int ricochetNumber, int ricochetRange, double damage, double particleSpacing, boolean excludeSource) {
        this.weapon = weapon;
        this.ricochetNumber = ricochetNumber;
        this.ricochetRange = ricochetRange;
        this.particleSpacing = particleSpacing;
        this.excludeSource = excludeSource;
        this.damage = damage;
    }

    public void spawn(@Nullable IGameEntity damager, @NotNull IGameLivingEntity victim, Location hitLocation) {
        if (ricochetNumber == 0)
            return;

        int maxDistIndex = 0;
        int numberOfElementsInList = 0;
        @SuppressWarnings("unchecked")
        Tuple<Double, IGameEnemy>[] nearList = new Tuple[ricochetNumber];
        double range = ricochetRange;

        nearList[0] = new Tuple<>(0.0, (IGameEnemy) victim);
        numberOfElementsInList += 1;

        for (Entity nearbyEnt: victim.getEntity().getNearbyEntities(range, range, range)) {
            IGameLivingEntity nearbyGameEnt = GameManager.getInstance().getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGameEnemy) || !nearbyGameEnt.isAlive())
                continue;

            double distSqr = nearbyEnt.getLocation().distanceSquared(victim.getEntity().getLocation());

            if (numberOfElementsInList < ricochetNumber){
                if (nearList[maxDistIndex] == null || distSqr > nearList[maxDistIndex].getA()){
                    maxDistIndex = numberOfElementsInList;
                }
                nearList[numberOfElementsInList] = new Tuple<>(distSqr, (IGameEnemy)nearbyGameEnt);
                numberOfElementsInList += 1;
            } else if (distSqr < nearList[maxDistIndex].getA()){
                nearList[maxDistIndex] = new Tuple<>(distSqr , (IGameEnemy)nearbyGameEnt);

                double maxDist = 0.0D;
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

        for (int i = 0 ; i < numberOfElementsInList; i++){
            LivingEntity hitVictim = nearList[i].getB().getLivingEntity();
            Location hitVictimLocation = hitVictim.getLocation();
            if (!(this.excludeSource && i == 0))
                nearList[i].getB().damage(damager, damageVal, DamageReason.RAYCAST, hitLocation);

            if (i < numberOfElementsInList-1) {
                LivingEntity nextVictim = nearList[i+1].getB().getLivingEntity();
                Vector vector = nextVictim.getLocation().add(
                        0, nextVictim.getHeight()/3, 0
                ).subtract(hitVictimLocation.add(0,hitVictim.getHeight()/3,0)).toVector();
                double length = vector.length();
                Vector normalized = vector.normalize();

                spawnParticlesLine(hitVictimLocation.add(0,hitVictim.getHeight()/3,0), normalized, length);
            }
        }

//        if (numberOfElementsInList != 0){
//            nearList[numberOfElementsInList-1].getB().damage(damager, damageVal, DamageReason.RAYCAST, hitLocation);
//            LivingEntity hitVictim = nearList[0].getB().getLivingEntity();
//            Location hitVictimLocation = hitVictim.getLocation();
//
//            Vector vector = victim.getLivingEntity().getLocation().add(
//                    0, victim.getLivingEntity().getHeight()/3, 0
//            ).subtract(hitVictimLocation.add(0, hitVictim.getHeight()/3, 0)).toVector();
//            double length = vector.length();
//            Vector normalized = vector.normalize();
//
//            spawnParticlesLine(hitVictimLocation.add(0,hitVictim.getHeight()/3,0), normalized ,length);
//        }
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
            iterations++;
        }
    }

    public double getDamage() {
        return damage;
    }

    public double getParticleSpacing() {
        return particleSpacing;
    }

    public double getRicochetRange() {
        return ricochetRange;
    }

    public int getRicochetNumber() {
        return ricochetNumber;
    }

    public IWeaponObject getWeapon() {
        return weapon;
    }
}
