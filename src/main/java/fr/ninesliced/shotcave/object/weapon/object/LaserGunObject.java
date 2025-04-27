package fr.ninesliced.shotcave.object.weapon.object;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletShootEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.object.weapon.bullet.LaserBullet;
import fr.ninesliced.shotcave.object.weapon.config.LaserGun;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.Random;

public class LaserGunObject extends GunObject {
    private final LaserGun laser;

    private double range;
    private double rangeRandomness;
    private double bulletSpeed;
    private Color particleColor;
    private double particleSize;
    private Particle rayParticle;
    private double particleSpacing;
    private double piercing;
    private double size;

    public LaserGunObject(IGame game, IGun gun, ItemStack item) {
        super(game, gun, item);

        this.laser = (LaserGun) gun;
        this.range = laser.getRange();
        this.rangeRandomness = laser.getRangeRandomness();
        this.bulletSpeed = laser.getBulletSpeed();
        this.particleColor = laser.getParticleColor();
        this.particleSize = laser.getParticleSize();
        this.rayParticle = laser.getRayParticle();
        this.particleSpacing = laser.getParticleSpacing();
        this.piercing = laser.getPiercing();
        this.size = laser.getSize();
    }

    @Override
    public void shootBullet(IGameEntity shooter, Location location, Vector shootDirection) {
        LaserBullet bullet = new LaserBullet(shooter.getGame(), location, shootDirection, this, shooter, (int) getRange());
        GameBulletShootEvent event = new GameBulletShootEvent(bullet);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public void update() {

    }

    private double getRandomRange() {
        return this.getRange() + (new Random().nextDouble(2) - 1D) * this.getRangeRandomness();
    }

    public LaserGun getLaser() {
        return laser;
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

    public void setRange(double range) {
        this.range = range;
    }

    public void setRangeRandomness(double rangeRandomness) {
        this.rangeRandomness = rangeRandomness;
    }

    public void setBulletSpeed(double bulletSpeed) {
        this.bulletSpeed = bulletSpeed;
    }

    public void setParticleColor(Color particleColor) {
        this.particleColor = particleColor;
    }

    public void setParticleSize(double particleSize) {
        this.particleSize = particleSize;
    }

    public void setRayParticle(Particle rayParticle) {
        this.rayParticle = rayParticle;
    }

    public void setParticleSpacing(double particleSpacing) {
        this.particleSpacing = particleSpacing;
    }

    public void setPiercing(double piercing) {
        this.piercing = piercing;
    }

    public void setSize(double size) {
        this.size = size;
    }
}
