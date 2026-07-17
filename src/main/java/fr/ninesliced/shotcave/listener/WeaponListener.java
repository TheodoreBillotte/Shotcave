package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletTravelEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerHitEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerShootEvent;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.WeaponManager;
import fr.ninesliced.shotcave.tool.ActionUtil;
import fr.ninesliced.shotcave.tool.DataContainer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;

public class WeaponListener implements Listener {

    @EventHandler(priority = EventPriority.LOW)
    public void shoot(PlayerInteractEvent event) {
        if (event.useInteractedBlock() == Event.Result.DENY && event.useItemInHand() == Event.Result.DENY) {
            return;
        }
        if (Objects.equals(event.getHand(), EquipmentSlot.OFF_HAND))
            return;
//        if (event.isCancelled())
//            return;

        Action action = event.getAction();
        if (!action.equals(Action.RIGHT_CLICK_AIR) && !action.equals(Action.RIGHT_CLICK_BLOCK))
            return;

        Player player = event.getPlayer();
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null || gamePlayer.isGhost())
            return;

        IWeaponObject weapon = WeaponManager.getInstance().getWeapon(gamePlayer);

        if (weapon instanceof IGunObject gun) {
            // Call the shoot event
            GamePlayerShootEvent shootEvent = new GamePlayerShootEvent(gamePlayer, gun);
            Bukkit.getPluginManager().callEvent(shootEvent);
            if (shootEvent.isCancelled()) return;

            gun.shoot(gamePlayer);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onLeftClickMeleeWeapon(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (!ActionUtil.isLeftClick(action))
            return;

        Player player = event.getPlayer();
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null || gamePlayer.isGhost())
            return;

        IWeaponObject weapon = WeaponManager.getInstance().getWeapon(gamePlayer);
        if (weapon == null || weapon instanceof IGunObject)
            return;

        // Call the hit event;
        GamePlayerHitEvent hitEvent = new GamePlayerHitEvent(gamePlayer, weapon);
        Bukkit.getPluginManager().callEvent(hitEvent);
        if (hitEvent.isCancelled()) return;

        weapon.onMeleeAttack(gamePlayer, null, 0);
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

    /**
     * Spawn decorator particle if needed
     *
     * @param event The event about the bullet travel
     */
    @EventHandler
    public void onTravel(GameBulletTravelEvent event) {
        IBullet bullet = event.getBullet();

        if (bullet.getWeapon().getGun().getDecorators().isEmpty())
            return;

        bullet.getWeapon().getGun().getDecorators().forEach(d ->
                d.spawn(bullet.getLocation().clone(), bullet.getDirection(), bullet.getDistanceTravelled())
        );
    }

}
