package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameMath;
import fr.theobosse.roguelike.ui.DisplayText;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.w3c.dom.Attr;

import java.util.Objects;

public class Health extends Collectible{

    public Health() {
        super("health", Material.APPLE, "§c%d ❤");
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

        AttributeInstance attribute = Objects.requireNonNull(player.getAttribute(Attribute.GENERIC_MAX_HEALTH));
        double maxHealth = attribute.getDefaultValue();
        int collectedHealth = this.doPickup(event.getItem(), (int) Math.round(player.getHealth()), (int) maxHealth);
        if (collectedHealth == 0)
            return;
        player.setHealth(GameMath.clamp(player.getHealth() + collectedHealth, 0.0, maxHealth));

        // Particles & Sound
        Location itemLocation = event.getItem().getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, itemLocation, 10);
        player.getWorld().playSound(itemLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);

        // Spawn floating text
        Vector playerDirection = player.getLocation().getDirection();
        Vector forward = new Vector(playerDirection.getX(), 0, playerDirection.getZ());
        forward.normalize().multiply(1.5);

        double amountHearts = ((double) collectedHealth) / 2;
        String amountDisplayed = amountHearts == ((int) amountHearts) ?
                String.valueOf((int) amountHearts) :
                String.valueOf(amountHearts);
        DisplayText.spawnFloatingText(itemLocation.clone().add(forward), "§c+" + amountDisplayed + " ❤", 0.0, 30);
    }
}
