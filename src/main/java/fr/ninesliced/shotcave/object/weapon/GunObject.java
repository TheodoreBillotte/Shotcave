package fr.ninesliced.shotcave.object.weapon;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class GunObject extends WeaponObject implements IGunObject {
    private final IGun gun;

    private int maxAmmo;
    private int ammoPerShot;
    private int burstCount;
    private int burstDelay;
    private double spread;

    public GunObject(IGame game, IGun gun, ItemStack item) {
        super(game, gun, item);
        this.gun = gun;

        this.maxAmmo = gun.getMaxAmmo();
        this.ammoPerShot = gun.getAmmoPerShot();
        this.burstCount = gun.getBurstCount();
        this.burstDelay = gun.getBurstDelay();
        this.spread = gun.getSpread();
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
    public void setMaxAmmo(int maxAmmo) {
        this.maxAmmo = maxAmmo;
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
    public boolean shoot(IGameEntity shooter) {
        return gun.shoot(shooter);
    }

    @Override
    public boolean shoot(IGameEntity shooter, Vector direction) {
        return gun.shoot(shooter, direction);
    }

    @Override
    public boolean shoot(IGameEntity shooter, Location location) {
        return gun.shoot(shooter, location);
    }

    @Override
    public boolean shoot(IGameEntity shooter, Location location, Vector direction) {
        return gun.shoot(shooter, location, direction);
    }

    @Override
    public void shootBullet(IGameEntity shooter, Location location, Vector direction) {
        gun.shootBullet(shooter, location, direction);
    }

    @Override
    public void playShootSound(Location location, ItemStack itemStack) {
        gun.playShootSound(location, itemStack);
    }

    @Override
    public void update(ItemStack itemStack) {
        gun.update(itemStack);
    }

    @Override
    public void setVariables(ContextVariables contextVariables, String id) {
        super.setVariables(contextVariables, id);

        contextVariables.setInt(id + "_maxAmmo", this::getMaxAmmo);
        contextVariables.setInt(id + "_ammoPerShot", this::getAmmoPerShot);
        contextVariables.setInt(id + "_burstCount", this::getBurstCount);
        contextVariables.setInt(id + "_burstDelay", this::getBurstDelay);
        contextVariables.setDouble(id + "_spread", this::getSpread);
    }
}
