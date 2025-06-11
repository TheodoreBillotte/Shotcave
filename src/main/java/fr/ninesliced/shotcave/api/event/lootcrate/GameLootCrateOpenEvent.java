package fr.ninesliced.shotcave.api.event.lootcrate;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import org.bukkit.event.Cancellable;

public class GameLootCrateOpenEvent extends GameEvent implements Cancellable {
    private final ILootCrate lootCrate;
    private final IGame game;

    private final IWeaponObject weapon;
    private final IGameEntity opener;
    private final Cause cause;
    private double damage;

    private boolean cancelled = false;
    private boolean loot = true;

    public GameLootCrateOpenEvent(IGame game, ILootCrate lootCrate, IGameEntity opener, double damage, Cause cause, IWeaponObject weapon) {
        super(game);

        this.game = game;
        this.lootCrate = lootCrate;
        this.opener = opener;
        this.damage = damage;
        this.cause = cause;
        this.weapon = weapon;
    }

    @Override
    public IGame getGame() {
        return game;
    }

    public ILootCrate getLootCrate() {
        return lootCrate;
    }

    public IGameEntity getOpener() {
        return opener;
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

    public boolean shouldLoot() {
        return loot;
    }

    public void setLoot(boolean loot) {
        this.loot = loot;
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
