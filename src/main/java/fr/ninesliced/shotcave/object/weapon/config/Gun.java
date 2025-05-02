package fr.ninesliced.shotcave.object.weapon.config;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.sounds.ISoundPlayer;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.object.weapon.bullet.BulletConfig;
import fr.ninesliced.shotcave.object.weapon.bullet.DecoratorParticle;
import fr.ninesliced.shotcave.sound.SoundPlayer;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.ItemLore;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Weapon that is capable of shooting and holding ammo.
 */
public abstract class Gun extends Weapon implements IGun {
    private final int maxAmmo;
    private final int ammoPerShot;
    private final boolean displayDamagePerSec;

    // Projectiles
    private final double spread;
    private final int numberBullets;
    private final int burstCount;
    private final int burstDelay;
    // SFX
    private final SoundPlayer shootSound;
    private final SoundPlayer noAmmoSound;

    // Decorator
    private final List<DecoratorParticle> decoratorParticles;

    private final BulletConfig bulletConfig;

    public Gun(ConfigurationSection section) {
        super(section);

        this.burstCount = section.getInt("burst-count", 1);
        this.burstDelay = section.getInt("burst-delay", 5);
        this.maxAmmo = section.getInt("max-ammo", 100);
        this.ammoPerShot = section.getInt("ammo-per-shot", 1);
        this.spread = section.getDouble("spread", 0.0d);
        this.numberBullets = section.getInt("number-bullets", 1);
        this.displayDamagePerSec = section.getBoolean("display-damage-per-sec", false);
        this.bulletConfig = BulletManager.getInstance().getBullet(section.getString("bullet"));
        this.decoratorParticles = BulletManager.getInstance().buildDecorators(section.getMapList("decorators"));

        // SFX
        if (section.getConfigurationSection("sound.shoot") == null)
            this.shootSound = new SoundPlayer(Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0f, 1.2f, 0.2f);
        else
            this.shootSound = new SoundPlayer(section.getConfigurationSection("sound.shoot"));

        if (section.getConfigurationSection("sound.no-ammo") == null)
            this.noAmmoSound = new SoundPlayer(Sound.BLOCK_IRON_DOOR_OPEN, 1.0f, 1.8f, 0.2f);
        else
            this.noAmmoSound = new SoundPlayer(section.getConfigurationSection("sound.no-ammo"));

        this.itemLore = new ItemLore();
    }

    @Override
    public IWeaponObject build(IGame game) {
        IGunObject gameObject = (IGunObject) super.build(game, true);
        ItemStack itemStack = gameObject.getItem();

        DataContainer dataContainer = new DataContainer(itemStack);
        dataContainer.setInt("ammo", this.getMaxAmmo());
        dataContainer.setDouble("last-collected-ammo-time", 0.0);
        dataContainer.setInt("last-collected-ammo-amount", 0);
        gameObject.update();

        return gameObject;
    }

    @Override
    public void initLore() {
        super.initLore();

        if (getDamage() != 0) {
            if (this.displayDamagePerSec) {
                itemLore.clearBucket(2);
                double damagePerSec = (getDamage() * this.numberBullets * this.burstCount) / (this.burstCount * ((double) this.burstDelay/20));
                itemLore.add(Text.format("weapon.lore.damage-per-sec", damagePerSec), 2);

            } else if (this.numberBullets != 1) {
                itemLore.clearBucket(2);
                itemLore.add(Text.format("weapon.lore.damage-per-shot", getDamage() * this.numberBullets, this.numberBullets, getDamage()), 2);
            }
        }

        if (this.burstCount > 1 && !this.displayDamagePerSec) {
            itemLore.add(Text.format("weapon.lore.burst", this.burstCount, ((double) this.burstDelay / 20)), 3);
        }
        if (this.spread != 0) {
            itemLore.add(Text.format("weapon.lore.spread", this.spread), 4);
        }
        if (getSpeed() != 0) {
            itemLore.add(Text.format("weapon.lore.speed", getSpeed()), 8);
        }

    }

    public int getMaxAmmo() {
        return maxAmmo;
    }

    public double getSpread() {
        return spread;
    }

    public int getAmmoPerShot() {
        return ammoPerShot;
    }

    public int getBurstCount() {
        return burstCount;
    }

    public int getBurstDelay() {
        return burstDelay;
    }

    public int getNumberBullets() {
        return this.numberBullets;
    }

    public ISoundPlayer getShootSound() {
        return shootSound;
    }

    public ISoundPlayer getNoAmmoSound() {
        return noAmmoSound;
    }

    public BulletConfig getBulletConfig() {
        return bulletConfig;
    }

    public List<DecoratorParticle> getDecorators() {
        return decoratorParticles;
    }
}
