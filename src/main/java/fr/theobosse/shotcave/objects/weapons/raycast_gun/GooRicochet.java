package fr.theobosse.shotcave.objects.weapons.raycast_gun;

import fr.theobosse.shotcave.api.entities.IGameEnemy;
import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.manager.EntityManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import net.minecraft.util.Tuple;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class GooRicochet extends RaycastGun  {
    private final int numberOfRicochet;
    private final double ricochetRange;

    public GooRicochet(ConfigurationSection section) {
        super(section);

        this.numberOfRicochet = section.getInt("number-of-ricochet", 3) - 1;
        this.ricochetRange = section.getDouble("number-of-ricochet", 4.5);

    }

    @Override
    public void onHit(LivingEntity damager, Damageable victim, Location hitLocation){
        super.onHit(damager, victim, hitLocation);

        int maxDistIndex = 0;
        int numberOfElementsInList = 0;
        Tuple<Double , IGameEnemy>[] nearList = new Tuple[numberOfRicochet];
        Double range = ricochetRange;

        for (Entity nearbyEnt: victim.getNearbyEntities(range, range, range)) {
            IGameLivingEntity nearbyGameEnt = EntityManager.getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGameEnemy enemy) || !nearbyGameEnt.isAlive() || nearbyEnt == victim )
                continue;

            double distSqr = nearbyEnt.getLocation().distanceSquared(victim.getLocation());

            if (numberOfElementsInList < numberOfRicochet){

                if (nearList[maxDistIndex] == null || distSqr > nearList[maxDistIndex].getA()){ maxDistIndex = numberOfElementsInList; }
                nearList[numberOfElementsInList] = new Tuple<>(distSqr , (IGameEnemy)nearbyGameEnt);
                numberOfElementsInList += 1;

            }else if(distSqr < nearList[maxDistIndex].getA()){

                nearList[maxDistIndex] = new Tuple<>(distSqr , (IGameEnemy)nearbyGameEnt);

                Double maxDist = 0D;
                for (int i = 0 ; i<numberOfRicochet ; i++){
                    if (maxDist <= nearList[maxDistIndex].getA()){
                        maxDist = nearList[maxDistIndex].getA();
                        maxDistIndex = i;
                    }
                }

            }

        }

        double damageVal = this.computeExtraDamage(damager);

        for (int i = 0 ; i<numberOfElementsInList-1 ; i++){

            IGameEnemy victimHit = nearList[i].getB();
            Location victimHitLocation = victimHit.getLivingEntity().getLocation();
            Vector vector = nearList[i+1].getB().getLivingEntity().getLocation().add(0,nearList[i+1].getB().getLivingEntity().getHeight()/2,0).subtract(victimHitLocation.add(0,victimHit.getLivingEntity().getHeight()/2,0)).toVector();
            double length = vector.length();
            Vector normalized = vector.normalize();

            victimHit.damage(damager, damageVal, DamageReason.RAYCAST, hitLocation);
            spawnParticlesLine(victimHitLocation.add(0,victimHit.getLivingEntity().getHeight()/2,0), normalized ,length);

        }

        if (numberOfElementsInList != 0){
            nearList[numberOfElementsInList-1].getB().damage(damager, damageVal, DamageReason.RAYCAST, hitLocation);

            IGameEnemy victimHit = nearList[0].getB();
            Location victimHitLocation = victimHit.getLivingEntity().getLocation();
            Vector vector = victim.getLocation().add(0,victim.getHeight()/2,0).subtract(victimHitLocation.add(0,victimHit.getLivingEntity().getHeight()/2,0)).toVector();
            double length = vector.length();
            Vector normalized = vector.normalize();
            spawnParticlesLine(victimHitLocation.add(0,victimHit.getLivingEntity().getHeight()/2,0), normalized ,length);
        }


    }

}
