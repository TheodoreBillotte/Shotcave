package fr.bytebroth.shotcave.event;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFadeEvent;

public class BlockGameEvent implements Listener {
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        event.setDropItems(false);
    }

    @EventHandler
    public void onBlockHatch(BlockFadeEvent event) {
        event.setCancelled(true);
    }
}
