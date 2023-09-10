package fr.theobosse.roguelike.events;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockGameEvent implements Listener {
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        event.setDropItems(false);
    }
}
