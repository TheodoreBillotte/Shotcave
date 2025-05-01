package fr.ninesliced.shotcave.object.weapon.bullet;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.util.Vector;

public abstract class DecoratorParticle {
    private final Particle particleType;
    private final int particleSize;
    private final Color particleColor;

    public DecoratorParticle(ConfigurationSection section) {
        if (section == null) {
            throw new IllegalArgumentException("ConfigurationSection cannot be null");
        }

        this.particleType = Particle.valueOf(section.getString("particle.type", "DUST").toUpperCase());
        this.particleSize = section.getInt("particle.size", 1);
        this.particleColor = Color.fromRGB(
                section.getInt("particle.color.r", 50),
                section.getInt("particle.color.g", 50),
                section.getInt("particle.color.b", 50)
        );
    }

    protected DecoratorParticle(DecoratorParticle decorator) {
        this.particleType = decorator.particleType;
        this.particleSize = decorator.particleSize;
        this.particleColor = decorator.particleColor;
    }

    public abstract void spawn(Location loc, Vector direction, double distance);

    protected void spawnParticle(Location loc) {
        World world = loc.getWorld();

        assert world != null;
        if (this.particleType.equals(Particle.DUST)) {
            world.spawnParticle(this.particleType, loc, 1, 0, 0, 0, 0.1,
                    new Particle.DustOptions(this.particleColor, this.particleSize));
        } else if (this.particleType.equals(Particle.NOTE)) {
            world.spawnParticle(this.particleType, loc, 1, 0, 0, 0, 0.1);
        } else {
            world.spawnParticle(this.particleType, loc, 1, 0, 0, 0, .01);
        }
    }

    @Override
    public abstract DecoratorParticle clone();
}
