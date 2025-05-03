package fr.ninesliced.shotcave.object.weapon.object;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.sounds.ISoundPlayer;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.object.weapon.config.Weapon;
import fr.ninesliced.shotcave.sound.SoundPlayer;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.UIManager;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import java.util.Random;

public abstract class GunObject extends WeaponObject implements IGunObject {
    private final IGun gun;

    private int maxAmmo;
    private int ammo;
    private int ammoPerShot;
    private int numberBullets;
    private int burstCount;
    private int burstDelay;
    private double spread;

    private double lastCollectedTime = 0;
    private int lastCollectedAmount = 0;

    private final ISoundPlayer shootSound;
    private final ISoundPlayer noAmmoSound;

    public GunObject(IGame game, IGun gun, ItemStack item) {
        super(game, gun, item);
        this.gun = gun;

        this.ammo = gun.getMaxAmmo();
        this.maxAmmo = gun.getMaxAmmo();
        this.ammoPerShot = gun.getAmmoPerShot();
        this.numberBullets = gun.getNumberBullets();
        this.burstCount = gun.getBurstCount();
        this.burstDelay = gun.getBurstDelay();
        this.spread = gun.getSpread();

        this.shootSound = gun.getShootSound().clone();
        this.noAmmoSound = gun.getNoAmmoSound().clone();
    }

    @Override
    public boolean shoot(IGameEntity shooter) {
        Location shootLocation = shooter.getEntity() instanceof LivingEntity living ?
                living.getEyeLocation() :
                shooter.getEntity().getLocation();
        return shoot(shooter, shootLocation, shootLocation.getDirection());
    }

    @Override
    public boolean shoot(IGameEntity shooter, Vector direction) {
        Location shootLocation = shooter.getEntity() instanceof LivingEntity living ?
                living.getEyeLocation() :
                shooter.getEntity().getLocation();
        return shoot(shooter, shootLocation, direction);
    }

    @Override
    public boolean shoot(IGameEntity shooter, Location location) {
        return shoot(shooter, location, location.getDirection());
    }

    @Override
    public boolean shoot(IGameEntity shooter, Location location, Vector direction) {
        // check for Cooldown and Ammo
        if (shooter instanceof IGamePlayer gamePlayer) {
            Player player = gamePlayer.getPlayer();
            if (player == null)
                return false;

            if (player.hasCooldown(getItem()))
                return false;

            if (ammo < getAmmoPerShot()) {
                this.noAmmoSound.play(location);
                return false;
            }

            // Remove ammo
            this.ammo -= getAmmoPerShot();

            // Update lore
            this.update();
            player.setCooldown(getItem(), (int) Math.max((getCooldown() * (1 - ArmorManager.getInstance().getCooldownReduction(gamePlayer) / 100)), 0));
        } else {
            ammo = -1;
        }

        IGame game = shooter.getGame();
        Random random = game.getRandom();

        final int range = (this instanceof LaserGunObject laser) ? (int) laser.getRange() : 10;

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

                    if (ammo > -1 && ((double) ammo) / ((double) getMaxAmmo()) <= Weapon.LOW_AMMO_PERCENTAGE)
                        this.noAmmoSound.play(location);
                    this.shootSound.play(location);
                }
            }, (long) j * getBurstDelay());
        }
        return true;
    }

    @Override
    public void update() {
        // Update lore
        double ratio = ((double) ammo) / ((double) getMaxAmmo());

        this.getItemLore().clearBucket(1);
        this.getItemLore().add(
                Text.format("weapon.lore.ammo",
                        ammo, getMaxAmmo(),
                        UIManager.getBar(ammo, getMaxAmmo(), 25)
                ), 1);

        this.getItemLore().applyLore(this.getItem(), true);

        ItemMeta itemMeta = this.getItem().getItemMeta();
        if (itemMeta instanceof org.bukkit.inventory.meta.Damageable damageableItemMeta) {
            damageableItemMeta = damageableItemMeta.clone();

            double max = getItem().getType().getMaxDurability();
            damageableItemMeta.setDamage((int) max - (int) (ratio * max));

            getItem().setItemMeta(damageableItemMeta);
        }
    }

    @Override
    public abstract void shootBullet(IGameEntity shooter, Location location, Vector direction);

    @Override
    public void onHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {
        this.applyEffectsToVictim(damager, victim);
        this.applyElementInteractions(damager, victim);
    }

    protected double getArmorDamageBoost(IGameLivingEntity shooter) {
        return ArmorManager.getInstance().getBulletDamage(shooter);
    }

    @Override
    public IGun getGun() {
        return gun;
    }

    @Override
    public int getMaxAmmo() {
        return maxAmmo;
    }

    @Override
    public int getAmmo() {
        return ammo;
    }

    @Override
    public int getAmmoPerShot() {
        return ammoPerShot;
    }

    @Override
    public int getBurstCount() {
        return burstCount;
    }

    @Override
    public int getBurstDelay() {
        return burstDelay;
    }

    @Override
    public double getSpread() {
        return spread;
    }

    @Override
    public int getNumberBullets() {
        return numberBullets;
    }

    @Override
    public double getLastCollectedTime() {
        return lastCollectedTime;
    }

    @Override
    public int getLastCollectedAmount() {
        return lastCollectedAmount;
    }

    @Override
    public ISoundPlayer getShootSound() {
        return shootSound;
    }

    @Override
    public ISoundPlayer getNoAmmoSound() {
        return noAmmoSound;
    }

    @Override
    public void setMaxAmmo(int maxAmmo) {
        this.maxAmmo = maxAmmo;
    }

    @Override
    public void setAmmo(int ammo) {
        this.ammo = Math.min(maxAmmo, ammo);
    }

    @Override
    public void setAmmoPerShot(int ammoPerShot) {
        this.ammoPerShot = ammoPerShot;
    }

    @Override
    public void setBurstCount(int burstCount) {
        this.burstCount = burstCount;
    }

    @Override
    public void setBurstDelay(int burstDelay) {
        this.burstDelay = burstDelay;
    }

    @Override
    public void setSpread(double spread) {
        this.spread = spread;
    }

    @Override
    public void setNumberBullets(int numberBullets) {
        this.numberBullets = numberBullets;
    }

    @Override
    public void setLastCollectedTime(double lastCollectedTime) {
        this.lastCollectedTime = lastCollectedTime;
    }

    @Override
    public void setLastCollectedAmount(int lastCollectedAmount) {
        this.lastCollectedAmount = lastCollectedAmount;
    }

    @Override
    public void setVariables(ContextVariables contextVariables, String id) {
        super.setVariables(contextVariables, id);

        contextVariables.setInt(id + "_maxAmmo", this::getMaxAmmo, this::setMaxAmmo);
        contextVariables.setInt(id + "_ammoPerShot", this::getAmmoPerShot, this::setAmmoPerShot);
        contextVariables.setInt(id + "_burstCount", this::getBurstCount, this::setBurstCount);
        contextVariables.setInt(id + "_burstDelay", this::getBurstDelay, this::setBurstDelay);
        contextVariables.setDouble(id + "_spread", this::getSpread, this::setSpread);
    }
}
