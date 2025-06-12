package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateDamagedEvent;
import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateOpenEvent;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameLootCrateModuleListener implements Listener {
    @EventHandler
    public void onLootCrateDamage(GameLootCrateDamagedEvent event) {
        ILootCrate lootCrate = event.getLootCrate();

        VariablesPackage variablesPackage = new VariablesPackage(lootCrate);
        lootCrate.getConfig().actions(event, variablesPackage, lootCrate);
    }

    @EventHandler
    public void onLootCrateOpen(GameLootCrateOpenEvent event) {
        ILootCrate lootCrate = event.getLootCrate();

        VariablesPackage variablesPackage = new VariablesPackage(lootCrate);
        lootCrate.getConfig().actions(event, variablesPackage, lootCrate);
    }
}
