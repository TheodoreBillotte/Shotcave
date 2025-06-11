package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateOpenEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerOpenLootCrateEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.WeaponManager;
import fr.ninesliced.shotcave.object.weapon.object.MeleeWeaponObject;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class LootCrateListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH)
    public void opened(PlayerInteractEvent event) {
        if (!(event.getAction().equals(Action.LEFT_CLICK_BLOCK) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK))) return;

//        Block clickedBlock = event.getClickedBlock(); // For some reason this causes problems (figure out why?)
        Block clickedBlock = event.getPlayer().getTargetBlockExact(5, FluidCollisionMode.NEVER);
        if (clickedBlock == null)
            return;

        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(event.getPlayer());
        if (gamePlayer == null || gamePlayer.isDead())
            return;

        IGame game = gamePlayer.getGame();
        Player player = gamePlayer.getPlayer();
        if (player == null || !game.isLootCrate(clickedBlock, game.getLevel()))
            return;

//        TileState tileState = (TileState) clickedBlock.getState();
        ILootCrate lootCrate = game.getLootCrate(clickedBlock);
        if (lootCrate == null) {
            return;
        }

        // Call the open lootcrate event
        GamePlayerOpenLootCrateEvent openLootCrateEvent = new GamePlayerOpenLootCrateEvent(gamePlayer, lootCrate, clickedBlock);
        Bukkit.getPluginManager().callEvent(openLootCrateEvent);
        if (openLootCrateEvent.isCancelled()) return;

        double damage = 0;
        if (event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
            IWeaponObject weapon = WeaponManager.getInstance().getWeapon(gamePlayer);
            boolean isMelee = weapon instanceof MeleeWeaponObject;
            damage = isMelee ? weapon.computeExtraDamage(gamePlayer) : 1.0;
        }

        // Open the lootcrate
        lootCrate.open(gamePlayer, 0, GameLootCrateOpenEvent.Cause.OPEN, null);
    }
}
