package fr.theobosse.roguelike.events;

import com.sun.jdi.InconsistentDebugInfoException;
import fr.theobosse.roguelike.game.Ammo;
import fr.theobosse.roguelike.game.LootCrate;
import fr.theobosse.roguelike.game.loot.LootTableManager;
import fr.theobosse.roguelike.game.weapons.Weapon;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.ItemBuilder;
import org.bukkit.*;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;
import java.util.Random;
import java.util.UUID;

public class LootCrateEvent implements Listener {

    @EventHandler
    public void opened(PlayerInteractEvent event) {
        //if (!event.getAction().equals(Action.LEFT_CLICK_BLOCK)) return;
        if (event.getClickedBlock() == null) return;

        Player player = event.getPlayer();
        Block clickedBlock = event.getClickedBlock();

        if (!LootCrate.isLootCrate(clickedBlock))
            return;

        TileState tileState = (TileState) event.getClickedBlock().getState();
        LootCrate lootCrate = LootCrate.getLootCrate(tileState);
        if (lootCrate == null) {
            DebugUtil.warning("LootCrateEvent.opened: lootCrate is null");
            return;
        }

        Location location = tileState.getLocation();
        lootCrate.open(location.getBlock());
    }
}
