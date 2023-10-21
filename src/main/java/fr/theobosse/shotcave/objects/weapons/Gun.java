package fr.theobosse.shotcave.objects.weapons;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.api.objects.sounds.ISoundPlayer;
import fr.theobosse.shotcave.api.objects.weapons.IGun;
import fr.theobosse.shotcave.api.manager.EntityManager;
import fr.theobosse.shotcave.tools.GameManager;
import fr.theobosse.shotcave.objects.Armor;
import fr.theobosse.shotcave.sound.SoundPlayer;
import fr.theobosse.shotcave.api.manager.DataContainer;
import fr.theobosse.shotcave.tools.ItemLore;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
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

    public Gun(ConfigurationSection section) {
        super(section);

        this.burstCount = section.getInt("burst-count", 1);
        this.burstDelay = section.getInt("burst-delay", 5);
        this.maxAmmo = section.getInt("max-ammo", 100);
        this.ammoPerShot = section.getInt("ammo-per-shot", 1);
        this.spread = section.getDouble("spread", 0.0d);
        this.numberBullets = section.getInt("number-bullets", 1);
        this.displayDamagePerSec = section.getBoolean("display-damage-per-sec", false);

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
    public static int getAmmo(Player player) {
        Weapon weapon = WeaponConfigManager.getWeapon(player);
        DataContainer dataContainer = WeaponConfigManager.getWeaponData(player);
        if (weapon instanceof Gun && dataContainer != null && dataContainer.containsInt("ammo")) {
            return dataContainer.getInt("ammo");
        }
        return -1;
    }

    public boolean shoot(LivingEntity shooter) {
        if (shooter.getEquipment() == null)
            return false;

        ItemStack itemStack = shooter.getEquipment().getItemInMainHand();
        DataContainer container = WeaponConfigManager.getWeaponData(shooter);
        if (container == null) {
            return false;
        }

        String id = container.getString("id");
        if (!(WeaponConfigManager.getWeapon(id) instanceof Gun weapon))
            return false;

        DataContainer weaponDataContainer = WeaponConfigManager.getWeaponData(shooter);
        Location playerLocation = shooter.getLocation();

        // check for Cooldown and Ammo
        if (shooter instanceof Player player) {
            if (player.getCooldown(itemStack.getType()) > 0 || weaponDataContainer == null)
                return false;
        }

        if (weaponDataContainer == null)
            return false;

        int ammo = weaponDataContainer.getInt("ammo");
        if (ammo < weapon.getAmmoPerShot()) {
            weapon.noAmmoSound.play(playerLocation);
            return false;
        }

        // Remove ammo
        weaponDataContainer.sub("ammo", weapon.getAmmoPerShot());

        // Update lore
        this.update(itemStack);
        IGame game = GameManager.getGame(shooter);
        Random random = game == null ? new Random() : game.getRandom();

        // Shoot bullet(s) (i.e. raycast, projectile, ...)
        for (int j = 0; j < weapon.getBurstCount(); j++) {
            Bukkit.getScheduler().runTaskLater(Shotcave.instance, () -> {

                for (int i = 0; i < weapon.numberBullets; i++) {
                    Location location = shooter.getLocation().clone();
                    location.setPitch((float) (location.getPitch() + (random.nextFloat(2) - 1) * weapon.getSpread()));
                    location.setYaw((float) (location.getYaw() + (new Random().nextDouble(2) - 1.0f) * weapon.getSpread()));
                    weapon.shootBullet(shooter, location.getDirection());

                    if (((double) ammo) / ((double) weapon.getMaxAmmo()) <= LOW_AMMO_PERCENTAGE) {
                        weapon.noAmmoSound.play(location);
                    }
                    weapon.playShootSound(location, itemStack);
                }

            }, (long) j * weapon.getBurstDelay());
        }

        // Reset cooldown
        if (shooter instanceof Player player)
            player.setCooldown(itemStack.getType(), (int) Math.max((weapon.getCooldown() * (1 - Armor.getCooldownReduction(shooter) / 100)), 0));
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

    public abstract void shootBullet(LivingEntity shooter, Vector direction);

    @Override
    public ItemStack build() {
        ItemStack itemStack = super.build();

        DataContainer dataContainer = new DataContainer(itemStack);
        dataContainer.setInt("ammo", this.getMaxAmmo());
        dataContainer.setDouble("last-collected-ammo-time", 0.0);
        dataContainer.setInt("last-collected-ammo-amount", 0);

        update(itemStack);

        return itemStack;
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
//        if (this.numberBullets > 1) {
//            itemLore.add("§c☃ Bullets per shot: §a" + (int) this.numberBullets);
//        }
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

    @Override
    public void onHit(LivingEntity shooter, Damageable victim, Location hitLocation) {
        IGameEntity enemy = EntityManager.getGameEntity(victim);
        if (!(enemy instanceof IGameLivingEntity livingEnemy))
            return;

        double damageVal = this.computeExtraDamage(shooter);

        livingEnemy.damage(shooter, damageVal, DamageReason.RAYCAST, hitLocation);
        this.applyEffects(livingEnemy, victim);
    }

    @Override
    protected double getArmorDamageBoost(LivingEntity shooter) {
        return Armor.getBulletDamage(shooter);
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
}
