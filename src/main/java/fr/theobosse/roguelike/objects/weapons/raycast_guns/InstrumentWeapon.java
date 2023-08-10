package fr.theobosse.roguelike.objects.weapons.raycast_guns;

import fr.theobosse.roguelike.objects.weapons.RaycastGun;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.util.Vector;

public class InstrumentWeapon extends RaycastGun {
    private double particleAngle = 0.0;
    private double particleRotationSpeed = Math.PI*0.5; // Radians per meter
    private double particleRotationRadius = 0.5; // Meters
    private double particle = Math.PI; // Radians per meter

    public InstrumentWeapon(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void spawnParticlesLine(Location startLoc, Vector direction, double maxDist, double startDist) {
        Location loc = startLoc.clone();
        Vector directionToAdd = direction.clone().multiply(getParticleSpacing());
        for (double m = startDist; m <= maxDist; m += getParticleSpacing()) {
            loc.add(directionToAdd);
            spawnParticle(loc.clone().add(
                    Math.cos(particleAngle) * particleRotationRadius,
                    Math.sin(particleAngle) * particleRotationRadius,
                    0
            ));

            particleAngle += getParticleSpacing() * particleRotationSpeed;
        }
    }
}
