package fr.theobosse.shotcave.game.death;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.game.death.ICorpse;
import fr.theobosse.shotcave.api.game.death.ICorpseRunnable;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class Corpse implements ICorpse {
    private final CorpseRunnable runnable;

    public Corpse(Player player, ArmorStand armorStand, double deathTime, Location deathLocation) {
        this.runnable = new CorpseRunnable(player, armorStand, deathTime, deathLocation);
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
