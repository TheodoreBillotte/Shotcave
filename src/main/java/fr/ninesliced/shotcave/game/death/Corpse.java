package fr.ninesliced.shotcave.game.death;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.game.death.ICorpse;
import fr.ninesliced.shotcave.api.game.death.ICorpseRunnable;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;

public class Corpse implements ICorpse {
    private final CorpseRunnable runnable;

    public Corpse(IGamePlayer player, IGameLivingEntity killer, ArmorStand armorStand, double deathTime, long faintDuration, Location deathLocation) {
        this.runnable = new CorpseRunnable(player, killer, armorStand, deathTime, faintDuration, deathLocation);
        this.runnable.runTaskTimer(Shotcave.instance, 0, 1);
    }

    public ItemStack[] getInventory() {
        return runnable.getInventory();
    }

    public double getTimeLeftMillis() {
        return this.runnable.getTimeLeftMillis();
    }

    public ICorpseRunnable getRunnable() {
        return runnable;
    }
}
