package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.SkullCreator;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class Money extends Collectible {

    public Money() {
        super("money", Material.EMERALD);
    }

    @Override
    public String getDroppedName(int amount) {
        return Text.format("money.label", amount);
    }

    @Override
    public void onPickup(EntityPickupItemEvent event) {
        event.setCancelled(true);
        if (!(event.getEntity() instanceof Player player))
            return;

        // Sanity checks
        Item item = event.getItem();
        Location itemLocation = item.getLocation();
        ItemStack itemStack = item.getItemStack();
        DataManager itemDataManager = new DataManager(itemStack);
        int collectedAmount = itemDataManager.getInt("amount");

        CollectInfo collectInfo = giveItem(itemStack, player);
        if (collectInfo != null) {
            item.remove();
            spawnFloatingText(player, "money.collected-popup", collectedAmount, itemLocation);
        }
    }

    @Override
    public CollectInfo giveItem(ItemStack itemStack, Player player) {
        DataManager itemDataManager = new DataManager(itemStack);

        if (!Collectible.isValidCollectible(itemStack, "money"))
            return null;

        Game game = GameManager.getGame(player);
        if (game == null)
            return null;

        // Collect item
        int collectedAmount = itemDataManager.getInt("amount");
        game.addMoney(collectedAmount);
        UIManager.newNotification(player, Text.format("money.collected-notif", collectedAmount));

        // Particles & Sound
        Location playerLocation = player.getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, playerLocation, 10);
        player.getWorld().playSound(playerLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        player.getWorld().playSound(playerLocation, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);

        return new CollectInfo(collectedAmount);
    }
}
