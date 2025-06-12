package fr.ninesliced.shotcave.api.event.lootcrate;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import org.bukkit.event.Cancellable;

public class GameLootCrateDamagedEvent extends GameLootCrateEvent implements Cancellable {
    private final IWeaponObject weapon;
    private final Cause cause;
    private double damage;

    private boolean cancelled = false;

    public GameLootCrateDamagedEvent(IGame game, ILootCrate lootCrate, IGameEntity opener, double damage, Cause cause, IWeaponObject weapon) {
        super(game, lootCrate, opener);
        this.damage = damage;
        this.cause = cause;
        this.weapon = weapon;
    }

    public Cause getCause() {
        return cause;
    }

    public IWeaponObject getWeapon() {
        return weapon;
    }

    public double getDamage() {
        return damage;
    }

    public void setDamage(double damage) {
        this.damage = damage;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public enum Cause {
        OPEN,
        WEAK_MELEE,
        MELEE,
        PROJECTILE,
        LASER,
        EXPLODE
    }
}
