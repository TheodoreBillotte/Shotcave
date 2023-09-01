package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.lootcrates.LootCrate;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class LootCrateEvent implements Listener {

    @EventHandler(priority = EventPriority.HIGH)
    public void opened(PlayerInteractEvent event) {
        if (!(event.getAction().equals(Action.LEFT_CLICK_BLOCK) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK))) return;

//        Block clickedBlock = event.getClickedBlock(); // For some reason this causes problems (figure out why?)
        Block clickedBlock = event.getPlayer().getTargetBlockExact(5, FluidCollisionMode.NEVER);
        if (clickedBlock == null) {
            return;
        }

        GamePlayer gamePlayer = GameManager.getGamePlayer(event.getPlayer());
        if (gamePlayer == null)
            return;
        if (gamePlayer.isGhost())
            return;

        Player player = gamePlayer.getPlayer().getPlayer();
        if (player == null)
            return;

        if (!LootCrate.isLootCrate(clickedBlock))
            return;

        TileState tileState = (TileState) clickedBlock.getState();
        LootCrate lootCrate = LootCrate.getLootCrate(tileState);
        if (lootCrate == null) {
            DebugUtil.warning("LootCrateEvent.opened: lootCrate is null");
            return;
        }

        Location location = tileState.getLocation();
        lootCrate.open(location.getBlock(), player);
    }
}
