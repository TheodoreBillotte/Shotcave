package fr.ninesliced.shotcave.object.weapon.config;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.object.weapon.object.LaserGunObject;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class LaserGun extends Gun {
    public final Particle rayParticle;
    private final double range;
    private final double rangeRandomness;
    private final double particleSpacing;

    private final double bulletSpeed; // In meters per second
    private final double particleSize;
    private final Color particleColor;

    private final double piercing;
    private final double size;

    public LaserGun(ConfigurationSection section) {
        super(section);

        this.range = section.getDouble("range");
        this.rangeRandomness = section.getDouble("range-randomness");
        this.bulletSpeed = section.getDouble("bullet-speed", 0f);
        this.piercing = section.getDouble("piercing", 1f);
        this.size = section.getDouble("size", 0.2f);

        this.rayParticle = Particle.valueOf(section.getString("particle.type", "REDSTONE").toUpperCase());
        this.particleSpacing = section.getDouble("particle.spacing", 0.1f);
        this.particleSize = section.getDouble("particle.size", 0.5f);
        this.particleColor = Color.fromRGB(
                section.getInt("particle.color.r", 50),
                section.getInt("particle.color.g", 50),
                section.getInt("particle.color.b", 50)
        );
    }

    @Override
    public void initLore() {
        super.initLore();
        if (this.rangeRandomness == 0)
            itemLore.add(Text.format("weapon.lore.range-single", this.range), 4);
        else
            itemLore.add(Text.format("weapon.lore.range-double", (this.range - this.rangeRandomness), (this.range + this.rangeRandomness)), 4);

        if (this.bulletSpeed != 0.0)
            itemLore.add(Text.format("weapon.lore.bullet-speed", this.bulletSpeed), 4);
    }

    public double getRange() {
        return range;
    }

    public double getRangeRandomness() {
        return rangeRandomness;
    }

    public double getBulletSpeed() {
        return bulletSpeed;
    }

    public Color getParticleColor() {
        return particleColor;
    }

    public double getParticleSize() {
        return particleSize;
    }

    public Particle getRayParticle() {
        return rayParticle;
    }

    public double getParticleSpacing() {
        return particleSpacing;
    }

    public double getPiercing() {
        return piercing;
    }

    public double getSize() {
        return size;
    }

    @Override
    public IWeaponObject getWeaponObjectInstance(IGame game, ItemStack itemStack) {
        return new LaserGunObject(game, this, itemStack);
    }
}

