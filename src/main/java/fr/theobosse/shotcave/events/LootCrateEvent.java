package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerOpenLootCrateEvent;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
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

        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(event.getPlayer());
        if (gamePlayer == null)
            return;
        if (gamePlayer.isGhost())
            return;

        Player player = gamePlayer.getPlayer();
        if (player == null)
            return;

        if (!LootCrate.isLootCrate(clickedBlock))
            return;

        TileState tileState = (TileState) clickedBlock.getState();
        LootCrate lootCrate = LootCrate.getLootCrate(tileState);
        if (lootCrate == null) {
            LoggerUtil.warning("LootCrateEvent.opened: lootCrate is null");
            return;
        }

        // Call the open lootcrate event
        GamePlayerOpenLootCrateEvent openLootCrateEvent = new GamePlayerOpenLootCrateEvent(gamePlayer, lootCrate, clickedBlock);
        Bukkit.getPluginManager().callEvent(openLootCrateEvent);
        if (openLootCrateEvent.isCancelled()) return;

        // Open the lootcrate
        lootCrate.open(clickedBlock, player);
    }
}
