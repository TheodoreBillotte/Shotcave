package fr.ninesliced.shotcave.object.weapon;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.sounds.ISoundPlayer;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.object.weapon.bullet.BulletConfig;
import fr.ninesliced.shotcave.object.weapon.raycast_gun.RaycastGun;
import fr.ninesliced.shotcave.sound.SoundPlayer;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.ItemLore;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import java.util.Random;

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
    // SFX
    private final SoundPlayer shootSound;
    private final SoundPlayer noAmmoSound;
    private final int burstCount;
    private final int burstDelay;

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

        // SFX
        if (section.getConfigurationSection("sound.shoot") == null)
            this.shootSound = new SoundPlayer(Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0, 1.2, 0.2);
        else
            this.shootSound = new SoundPlayer(section.getConfigurationSection("sound.shoot"));

        if (section.getConfigurationSection("sound.no-ammo") == null)
            this.noAmmoSound = new SoundPlayer(Sound.BLOCK_IRON_DOOR_OPEN, 1.0, 1.8, 0.2);
        else
            this.noAmmoSound = new SoundPlayer(section.getConfigurationSection("sound.no-ammo"));

        this.itemLore = new ItemLore();
    }

    /**
     * Returns the ammo of the gun that the player is holding, or -1 if the player is not holding a gun
     * @param player The player to check for
     * @return The ammo of the gun, or -1 if no gun is held
     */
    public static int getAmmo(IGamePlayer player) {
        IWeaponObject weapon = WeaponConfigManager.getInstance().getWeapon(player);
        IDataContainer dataContainer = WeaponConfigManager.getInstance().getWeaponData(player);
        if (weapon instanceof IGunObject && dataContainer != null && dataContainer.containsInt("ammo")) {
            return dataContainer.getInt("ammo");
        }
        return -1;
    }

    public boolean shoot(IGameEntity shooter) {
        Location shootLocation = shooter.getEntity() instanceof LivingEntity living ?
                living.getEyeLocation() :
                shooter.getEntity().getLocation();
        return shoot(shooter, shootLocation, shootLocation.getDirection());
    }

    public boolean shoot(IGameEntity shooter, Vector direction) {
        Location shootLocation = shooter.getEntity() instanceof LivingEntity living ?
                living.getEyeLocation() :
                shooter.getEntity().getLocation();
        return shoot(shooter, shootLocation, direction);
    }

    public boolean shoot(IGameEntity shooter, Location location) {
        return shoot(shooter, location, location.getDirection());
    }

    public boolean shoot(IGameEntity shooter, Location location, Vector direction) {
        int ammo;
        ItemStack itemStack;

        // check for Cooldown and Ammo
        if (shooter instanceof IGamePlayer gamePlayer) {
            IDataContainer weaponDataContainer = WeaponConfigManager.getInstance().getWeaponData(gamePlayer);
            Player player = gamePlayer.getPlayer();
            if (weaponDataContainer == null || player == null)
                return false;

            itemStack = player.getInventory().getItemInMainHand();
            if (player.getCooldown(itemStack.getType()) > 0)
                return false;

            ammo = weaponDataContainer.getInt("ammo");
            if (ammo < getAmmoPerShot()) {
                noAmmoSound.play(location);
                return false;
            }

            // Remove ammo
            weaponDataContainer.sub("ammo", getAmmoPerShot());

            // Update lore
            this.update(itemStack);
            player.setCooldown(itemStack.getType(), (int) Math.max((getCooldown() * (1 - ArmorManager.getInstance().getCooldownReduction(gamePlayer) / 100)), 0));
        } else {
            ammo = -1;
            itemStack = null;
        }

        IGame game = shooter.getGame();
        Random random = game.getRandom();

        final int range = (this instanceof RaycastGun ray) ? (int) ray.getRange() : 10;

        // Shoot bullet(s) (i.e. raycast, projectile, ...)
        for (int j = 0; j < getBurstCount(); j++) {
            Bukkit.getScheduler().runTaskLater(Shotcave.instance, () -> {
                for (int i = 0; i < numberBullets; i++) {
                    Vector shootDirection = direction.clone();

                    shootDirection.setX(shootDirection.getX() + (random.nextFloat() - 0.5F) * getSpread() / (range * 2));
                    shootDirection.setZ(shootDirection.getZ() + (random.nextFloat() - 0.5F) * getSpread() / (range * 2));
                    shootDirection.setY(shootDirection.getY() + (random.nextFloat() - 0.5F) * getSpread() / (range * 2));
                    shootDirection.normalize();

                    shootBullet(shooter, location, shootDirection);

                    if (ammo > -1 && ((double) ammo) / ((double) getMaxAmmo()) <= LOW_AMMO_PERCENTAGE)
                        noAmmoSound.play(location);
                    playShootSound(location, itemStack);
                }
            }, (long) j * getBurstDelay());
        }
        return true;
    }

    public void playShootSound(Location location, ItemStack itemStack) {
        shootSound.play(location);
    }

    public void update(ItemStack itemStack) {
        DataContainer weaponDataContainer = new DataContainer(itemStack);

        // Update lore
        int ammo = weaponDataContainer.getInt("ammo");
        double ratio = ((double) ammo) / ((double) getMaxAmmo());

        this.getItemLore().clearBucket(1);
        this.getItemLore().add(
                Text.format("weapon.lore.ammo",
                        ammo, getMaxAmmo(),
                        UIManager.getBar(weaponDataContainer.getInt("ammo"), getMaxAmmo(), 25)
                ), 1);

        this.getItemLore().applyLore(itemStack, true);

        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta instanceof org.bukkit.inventory.meta.Damageable damageableItemMeta) {
            damageableItemMeta = damageableItemMeta.clone();

            double max = itemStack.getType().getMaxDurability();
            damageableItemMeta.setDamage((int) max - (int) (ratio * max));

            itemStack.setItemMeta(damageableItemMeta);
        }
    }

    public abstract void shootBullet(IGameEntity shooter, Location location, Vector direction);

    @Override
    public IWeaponObject build(IGame game) {
        IWeaponObject gameObject = super.build(game);
        ItemStack itemStack = gameObject.getItem();

        DataContainer dataContainer = new DataContainer(itemStack);
        dataContainer.setInt("ammo", this.getMaxAmmo());
        dataContainer.setDouble("last-collected-ammo-time", 0.0);
        dataContainer.setInt("last-collected-ammo-amount", 0);
        update(itemStack);

        return gameObject;
    }

    @Override
    protected IWeaponObject getWeaponObjectInstance(IGame game, ItemStack itemStack) {
        return new GunObject(game, this, itemStack);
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

    // TODO: should use IGameLivingEntity
    @Override
    public void onHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {
        this.applyEffectsToVictim(damager, victim);
        this.applyElementInteractions(damager, victim);
    }

    @Override
    protected double getArmorDamageBoost(IGameLivingEntity shooter) {
        return ArmorManager.getInstance().getBulletDamage(shooter);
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

    public ISoundPlayer getShootSound() {
        return shootSound;
    }

    public ISoundPlayer getNoAmmoSound() {
        return noAmmoSound;
    }

    public BulletConfig getBulletConfig() {
        return bulletConfig;
    }
}
