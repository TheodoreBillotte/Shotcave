package fr.theobosse.roguelike.objects.weapons.raycast_gun;

import fr.theobosse.roguelike.sound.MusicPlayer;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class InstrumentWeapon extends RaycastGun {
    private final Particle spinParticle;
    private final double particleRotationSpeed; // Radians per meter
    private final double particleRotationRadius; // Meters
    private final double particle = Math.PI; // Radians per meter
    private final String melody;
    private final MusicPlayer musicPlayer;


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
    public ItemStack build() {
        ItemStack itemStack = super.build();

        DataManager dataManager = new DataManager(itemStack);
        dataManager.setInt("note", 0);

        return itemStack;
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
            spawnSpinParticle(loc.clone().add(originParticlePos), 0.5);
            particleAngle += getParticleSpacing() * particleRotationSpeed;
        }
    }

    public void spawnRayParticle(Location loc) {
        assert loc.getWorld() != null;
        loc.getWorld().spawnParticle(rayParticle, loc, 1, 0, 0, 0, .1);
    }

    public void spawnSpinParticle(Location loc, double color) {
        assert loc.getWorld() != null;
        loc.getWorld().spawnParticle(spinParticle, loc, 1, 0, 0, 0, color);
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

    @Override
    public void playShootSound(Location location, ItemStack itemStack) {
        assert location.getWorld() != null;

        DataManager data = new DataManager(itemStack);
        if (data.containsInt("note")) {
            this.musicPlayer.playNote(data.getInt("note"), location);
            data.setInt("note", (data.getInt("note") + 1) % musicPlayer.musicLength);
        } else {
            DebugUtil.warning("InstrumentWeapon.playShootSound: attempt to play sound while no 'note' attribute is defined ");
        }
    }
}
