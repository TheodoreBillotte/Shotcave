package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameMath;
import fr.theobosse.roguelike.tools.EntityUtil;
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

import javax.xml.crypto.Data;

public class Health extends Collectible {

    public Health() {
        super("health", Material.APPLE, true);
    }


    @Override
    public String getDroppedName(int amount) {
        return Text.format("health.label", amount);
    }

    @Override
    public void onPickup(EntityPickupItemEvent event) {
        event.setCancelled(true);

        Player player = (Player) event.getEntity();
        ItemStack itemStack = event.getItem().getItemStack();

        CollectInfo collectInfo = giveItem(itemStack, player);
        DataManager itemData = new DataManager(itemStack);
        /*
        if (collectorMissingAmount >= totalItemAmount) {
            // If the item has less to offer than what the collector is missing, let them collect everything
            item.remove();
            return totalItemAmount;
        } else {
            // If the item has more to offer than what the collector is missing, only give them what is needed
            int amountAfterCollect = totalItemAmount - collectorMissingAmount;
            item.remove();
            this.spawnItem(item.getLocation(), amountAfterCollect);

            return collectorMissingAmount;
        }
         */
        if (collectInfo != null) {
            Item item = event.getItem();
            int totalItemAmount = getTotalItemAmount(itemStack);
            if (collectInfo.amount() >= itemData.getInt("amount"))
                item.remove();
            else {
                item.remove();
                this.spawnItem(item.getLocation(), totalItemAmount - collectInfo.amount());
            }
        }
    }

    @Override
    public CollectInfo giveItem(ItemStack itemStack, Player player) {
        if (!Collectible.isValidCollectible(itemStack, "health"))
            return null;

        DataManager itemDataManager = new DataManager(itemStack);

        int amount = itemDataManager.getInt("amount");

        double maxHealth = EntityUtil.getMaxHeath(player);
        int collectedHealth = this.getPickupAmount(itemStack, (int) Math.round(player.getHealth()), (int) maxHealth);
        if (collectedHealth == 0)
            return null;
        player.setHealth(GameMath.clamp(player.getHealth() + collectedHealth, 0.0, maxHealth));
        UIManager.newNotification(player, Text.format("health.collected-notif", collectedHealth));

        // Particles & Sound
        Location playerLocation = player.getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, playerLocation, 10);
        player.getWorld().playSound(playerLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        player.getWorld().playSound(playerLocation, Sound.ENTITY_GENERIC_EAT, 1.0f, 1.0f);


        // Spawn floating text
        spawnFloatingText(player, "health.collected-popup", collectedHealth, playerLocation);

        return new CollectInfo(collectedHealth);
    }
}
