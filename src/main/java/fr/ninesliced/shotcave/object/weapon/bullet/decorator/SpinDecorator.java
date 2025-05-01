package fr.ninesliced.shotcave.object.weapon.bullet.decorator;

import fr.ninesliced.shotcave.object.weapon.bullet.DecoratorParticle;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.util.Vector;

public class SpinDecorator extends DecoratorParticle {
    private final double particleRotationSpeed; // Radians per meter
    private final double particleRotationRadius; // Meters

    public SpinDecorator(ConfigurationSection section) {
        super(section);

        this.particleRotationRadius = section.getDouble("rotation-radius", 0.5); // In meters
        this.particleRotationSpeed = 2 * Math.PI * section.getDouble("rotation-speed", 0.1); // In turns per meter
    }

    public SpinDecorator(SpinDecorator decorator) {
        super(decorator);

        this.particleRotationRadius = decorator.particleRotationRadius;
        this.particleRotationSpeed = decorator.particleRotationSpeed;
    }

    @Override
    public void spawn(Location loc, Vector direction, double distance) {
        Vector perpendicularVector = getPerpendicularVector(direction).multiply(particleRotationRadius);
        double angle = distance * particleRotationSpeed;

        loc.add(perpendicularVector.rotateAroundAxis(direction, angle));
        spawnParticle(loc);
    }

    @Override
    public DecoratorParticle clone() {
        return new SpinDecorator(this);
    }

    private Vector getPerpendicularVector(Vector v) {
        // https://math.stackexchange.com/questions/137362/how-to-find-perpendicular-vector-to-another-vector
        double x = v.getX();
        double y = v.getY();
        double z = v.getZ();
        Vector res = new Vector(z, z, -x - y);
        if (res.isZero())
            return new Vector(-y - z, x, x);
        return res;
    }
}
