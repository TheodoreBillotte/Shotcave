package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.Enemy;
import fr.theobosse.roguelike.sound.SoundPlayer;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

/**
 * Weapon that is capable of shooting and holding ammo.
 */
public abstract class Gun extends Weapon {
    private final int maxAmmo;
    private final int ammoPerShot;

    // Projectiles
    private final double spread;
    private final double numberBullets;

    // SFX
    private final SoundPlayer soundShoot;
    private final SoundPlayer soundNoAmmo;

    public Gun(ConfigurationSection section) {
        super(section);

        this.maxAmmo = section.getInt("max-ammo", 100);
        this.ammoPerShot = section.getInt("ammo-per-shot", 1);
        this.spread = section.getDouble("spread", 0.0d);
        this.numberBullets = section.getInt("number-bullets", 1);

        // SFX
        ConfigurationSection soundSection = section.getConfigurationSection("sound");
        if (soundSection == null) {
            this.soundShoot = new SoundPlayer();
            this.soundNoAmmo = new SoundPlayer();
        } else {
            this.soundShoot = new SoundPlayer(soundSection.getConfigurationSection("shoot"));
            this.soundNoAmmo = new SoundPlayer(soundSection.getConfigurationSection("no-ammo"));
        }
    }

    public static boolean shoot(Player player) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        DataManager container = getWeaponData(player);
        if (container == null) {
            return false;
        }

        String id = container.getString("id");
        if (!(Weapon.getWeapon(id) instanceof Gun weapon))
            return false;

        DataManager weaponDataManager = Weapon.getWeaponData(player);
        Location playerLocation = player.getLocation();

        // check for Cooldown and Ammo
        if (player.getCooldown(itemStack.getType()) > 0 || weaponDataManager == null)
            return false;

        int ammo = weaponDataManager.getInt("ammo");
        if (ammo < weapon.getAmmoPerShot()) {
            weapon.soundNoAmmo.play(playerLocation);
            return false;
        }

        // Remove ammo
        weaponDataManager.sub("ammo", weapon.getAmmoPerShot());

        // Shoot bullet(s) (i.e. raycast, projectile, ...)

        for (int j = 0; j < weapon.getBurstCount(); j++) {
            Bukkit.getScheduler().runTaskLater(RogueLike.instance, () -> {

                for (int i = 0; i < weapon.numberBullets; i++) {
                    Location location = player.getLocation().clone();
                    location.setPitch(location.getPitch() + (float) ((Math.random() * 2 - 1) * weapon.getSpread()));
                    location.setYaw(location.getYaw() + (float) ((Math.random() * 2 - 1) * weapon.getSpread()));
                    weapon.shootBullet(player, location.getDirection());

                    if (((double) ammo) / ((double) weapon.getMaxAmmo()) <= LOW_AMMO_PERCENTAGE) {
                        weapon.soundNoAmmo.play(playerLocation);
                    }
                    weapon.soundShoot.play(playerLocation);
                }

            }, j*weapon.getBurstDelay());
        }

        // Reset cooldown
        player.setCooldown(itemStack.getType(), (int)Math.max((weapon.getCooldown()*(1 - Armor.getPlayerCooldownReduction(player))),0));
        return true;
    }

    public abstract void shootBullet(Player player, Vector direction);


    public ItemStack build() {
        ItemStack itemStack = super.build();

        DataManager dataManager = new DataManager(itemStack);
        dataManager.setInt("ammo", this.getMaxAmmo());
        dataManager.setDouble("last-collected-ammo-time", 0.0);
        dataManager.setInt("last-collected-ammo-amount", 0);

        return itemStack;
    }

    public void onHit(Player player, Damageable hitEntity) {
        Enemy enemy = Enemy.getEnemy(hitEntity);
        if (enemy != null) {
            double armorDamageBoost = Armor.getPlayerBulletDamage(player);
            double damage = getDamage() * (1+((armorDamageBoost/100)));
            enemy.hurt(hitEntity, player, damage);
            if (getIsFire()) {
                hitEntity.setFireTicks(getFireLen());
            }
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
}
