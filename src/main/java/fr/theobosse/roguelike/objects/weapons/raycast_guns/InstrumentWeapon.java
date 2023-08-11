package fr.theobosse.roguelike.objects.weapons.raycast_guns;

import fr.theobosse.roguelike.objects.weapons.RaycastGun;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.util.Vector;
import org.joml.Matrix2d;
import org.joml.Matrix3d;

public class InstrumentWeapon extends RaycastGun {
    private double particleAngle = 0.0;
    private double particleRotationSpeed = Math.PI*0.1; // Radians per meter
    private double particleRotationRadius = 0.5; // Meters
    private double particle = Math.PI; // Radians per meter

    public InstrumentWeapon(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void spawnParticlesLine(Location startLoc, Vector direction, double maxDist, double startDist) {
        Location loc = startLoc.clone();
        Vector directionToAdd = direction.clone().multiply(getParticleSpacing());
        Vector perpendicularVector = getPerpendicularVector(direction).multiply(particleRotationRadius);
        for (double m = startDist; m <= maxDist; m += getParticleSpacing()) {
            loc.add(directionToAdd);
            Vector originParticlePos = perpendicularVector.clone().rotateAroundAxis(direction, particleAngle);

            spawnParticle(loc.clone().add(originParticlePos));
            particleAngle += getParticleSpacing() * particleRotationSpeed;
        }
    }

    @Override
    public void spawnParticle(Location loc) {
        assert loc.getWorld() != null;
        loc.getWorld().spawnParticle(rayParticle, loc, 1, 0, 0, 0, .01);
    }

    private Vector getPerpendicularVector(Vector v) {
        // https://math.stackexchange.com/questions/137362/how-to-find-perpendicular-vector-to-another-vector
        double x = v.getX();
        double y = v.getY();
        double z = v.getZ();
        Vector res = new Vector(z, z,-x-y);
        if (res.isZero())
            return new Vector(-y-z, x, x);
        return res;
    }

    private void rotatePointToAxis(Vector point, Vector axis) {
        // https://math.stackexchange.com/questions/61547/rotation-of-a-vector-distribution-to-align-with-a-normal-vector
//        double kx = axis.getX();
//        double ky = axis.getY();
//        double kz = axis.getZ();
//        Matrix3d axisCross = new Matrix3d(
//            0, -kz, ky,
//            kz, 0, -kx,
//            -ky, kx, 0
//        );
    }
}
