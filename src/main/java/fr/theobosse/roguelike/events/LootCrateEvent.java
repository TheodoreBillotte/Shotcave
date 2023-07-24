package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.LootCrate;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.*;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class LootCrateEvent implements Listener {

    @EventHandler
    public void opened(PlayerInteractEvent event) {
        if (!event.getAction().equals(Action.LEFT_CLICK_BLOCK)) return;
        if (event.getClickedBlock() == null) return;

        if (!(event.getClickedBlock() instanceof TileState))
            return;
        TileState blockState = (TileState) event.getClickedBlock().getState();
        LootCrate lootCrate = LootCrate.getLootCrate(blockState);
        Location location = blockState.getLocation();
        if (lootCrate == null) return;

        lootCrate.open(location.getBlock());
    }
}
