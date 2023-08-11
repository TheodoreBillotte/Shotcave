package fr.theobosse.roguelike.objects.weapons.raycast_guns;

import fr.theobosse.roguelike.objects.weapons.RaycastGun;
import fr.theobosse.roguelike.sound.MusicPlayer;
import net.minecraft.sounds.Music;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.util.Vector;
import org.joml.Matrix2d;
import org.joml.Matrix3d;

import javax.annotation.meta.Exclusive;

public class InstrumentWeapon extends RaycastGun {
    private Particle spinParticle;
    private double particleRotationSpeed; // Radians per meter
    private double particleRotationRadius; // Meters
    private double particle = Math.PI; // Radians per meter
    private String melody;
    private MusicPlayer musicPlayer;


    private int note = 0;
    private double particleAngle = 0.0;

    public InstrumentWeapon(ConfigurationSection section) {
        super(section);

        this.spinParticle = Particle.valueOf(section.getString("spin-particle", "REDSTONE"));
        this.particleRotationRadius = section.getDouble("particle-rotation-radius", 0.5); // In meters
        this.particleRotationSpeed = 2 * Math.PI * section.getDouble("particle-rotation-speed", 0.1); // In turns per meter

        this.melody = section.getString("melody", ".");
        this.musicPlayer = new MusicPlayer(melody, this.getShootSound().getSound());
    }

    @Override
    public void spawnParticlesLine(Location startLoc, Vector direction, double maxDist, double startDist) {
        Location loc = startLoc.clone();
        Vector directionToAdd = direction.clone().multiply(getParticleSpacing());
        Vector perpendicularVector = getPerpendicularVector(direction).multiply(particleRotationRadius);
        for (double m = startDist; m <= maxDist; m += getParticleSpacing()) {
            loc.add(directionToAdd);
            Vector originParticlePos = perpendicularVector.clone().rotateAroundAxis(direction, particleAngle);

            spawnRayParticle(loc);
            spawnSpinParticle(loc.clone().add(originParticlePos));
            particleAngle += getParticleSpacing() * particleRotationSpeed;
        }
    }

    public void spawnRayParticle(Location loc) {
        assert loc.getWorld() != null;
        loc.getWorld().spawnParticle(rayParticle, loc, 1, 0, 0, 0, .1);
    }
    public void spawnSpinParticle(Location loc) {
        assert loc.getWorld() != null;
        loc.getWorld().spawnParticle(spinParticle, loc, 1, 0, 0, 0, .01);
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

    @Override
    public void playShootSound(Location location) {
        assert location.getWorld() != null;
        this.musicPlayer.playNote(note, location);
        note = (note + 1) % musicPlayer.musicLength;
        //location.getWorld().playSound(location, this.getShootSound().getSound(), 1, 1);
        //soundShoot.play(location);
    }
}
