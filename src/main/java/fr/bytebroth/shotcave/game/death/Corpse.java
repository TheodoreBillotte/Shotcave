package fr.bytebroth.shotcave.game.death;

import fr.bytebroth.shotcave.Shotcave;
import fr.bytebroth.shotcave.api.game.death.ICorpse;
import fr.bytebroth.shotcave.api.game.death.ICorpseRunnable;
import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;

public class Corpse implements ICorpse {
    private final CorpseRunnable runnable;

    public Corpse(IGamePlayer player, ArmorStand armorStand, double deathTime, long faintDuration, Location deathLocation) {
        this.runnable = new CorpseRunnable(player, armorStand, deathTime, faintDuration, deathLocation);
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
