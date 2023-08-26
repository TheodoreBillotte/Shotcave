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
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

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
        if (!Collectible.isValidCollectible(itemStack, "health"))
            return;

        DataManager itemDataManager = new DataManager(itemStack);

        int amount = itemDataManager.getInt("amount");

        double maxHealth = EntityUtil.getMaxHeath(player);
        int collectedHealth = this.pickupItem(event.getItem(), (int) Math.round(player.getHealth()), (int) maxHealth);
        if (collectedHealth == 0)
            return;
        player.setHealth(GameMath.clamp(player.getHealth() + collectedHealth, 0.0, maxHealth));
        UIManager.newNotification(player, Text.format("health.collected-notif", collectedHealth));

        // Particles & Sound
        Location itemLocation = event.getItem().getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, itemLocation, 10);
        player.getWorld().playSound(itemLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        player.getWorld().playSound(itemLocation, Sound.ENTITY_GENERIC_EAT, 1.0f, 1.0f);

        // Spawn floating text
        Vector playerDirection = player.getLocation().getDirection();
        Vector forward = new Vector(playerDirection.getX(), 0, playerDirection.getZ());
        forward.normalize().multiply(1.5);

//        double amountHearts = ((double) collectedHealth) / 2;
//        String amountDisplayed = amountHearts == ((int) amountHearts) ?
//                String.valueOf((int) amountHearts) :
//                String.valueOf(amountHearts);
        DisplayText.spawnFloatingText(itemLocation.clone().add(forward), Text.format("health.collected-popup", collectedHealth), 0.0, 30);
    }
}
