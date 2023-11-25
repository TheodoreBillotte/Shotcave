package fr.theobosse.shotcave.event;

import fr.theobosse.shotcave.api.event.player.GamePlayerHitEvent;
import fr.theobosse.shotcave.api.event.player.GamePlayerShootEvent;
import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.objects.weapons.IWeapon;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.weapon.Gun;
import fr.theobosse.shotcave.tool.ActionUtil;
import fr.theobosse.shotcave.tool.DataContainer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class WeaponEvent implements Listener {

    @EventHandler(priority = EventPriority.LOW)
    public void shoot(PlayerInteractEvent event) {
        if (event.useInteractedBlock() == Event.Result.DENY && event.useItemInHand() == Event.Result.DENY) {
            return;
        }

        Action action = event.getAction();
        if (!action.equals(Action.RIGHT_CLICK_AIR) && !action.equals(Action.RIGHT_CLICK_BLOCK))
            return;

        Player player = event.getPlayer();
        IWeapon weapon = WeaponConfigManager.getWeaponStatic(player);
        if (weapon == null)
            return;
        if (weapon instanceof Gun gun) {
            // Call the shoot event
            IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
            if (gamePlayer != null) {
                GamePlayerShootEvent shootEvent = new GamePlayerShootEvent(gamePlayer, gun);
                Bukkit.getPluginManager().callEvent(shootEvent);
                if (shootEvent.isCancelled()) return;
            }

            gun.shoot(player);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onLeftClickMeleeWeapon(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (!ActionUtil.isLeftClick(action))
            return;

        Player player = event.getPlayer();
        IWeapon weapon = WeaponConfigManager.getWeaponStatic(player);
        if (weapon == null || weapon instanceof Gun)
            return;

        // Call the hit event
        IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
        if (gamePlayer != null) {
            GamePlayerHitEvent hitEvent = new GamePlayerHitEvent(gamePlayer, weapon);
            Bukkit.getPluginManager().callEvent(hitEvent);
            if (hitEvent.isCancelled()) return;
        }

        weapon.onMeleeAttack(player, null, 0);
    }

    /**
     * Prevent weapons that are blocks from being placed in the world.
     *
     * @param event The event about the placed block
     */
    @EventHandler
    public void onWeaponPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        DataContainer data = new DataContainer(item);

        if (!data.contains("type", PersistentDataType.STRING))
            return;

        String type = data.get("type", PersistentDataType.STRING);
        if (type.equals("weapon"))
            event.setCancelled(true);
    }

}
