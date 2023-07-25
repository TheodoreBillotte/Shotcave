package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.ui.DisplayText;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class Health extends Collectible{

    public Health() {
        super("health", Material.APPLE);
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
        player.setHealth(Math.min(20.0, player.getHealth() + amount));
        //TODO: drop plus de health si le collectible a plus du max health, et faire une fonction générale pour gérer ce genre de cas
        event.getItem().remove();

        // Particles & Sound
        Location itemLocation = event.getItem().getLocation();
        player.getWorld().spawnParticle(Particle.CRIT, itemLocation, 10);
        player.getWorld().playSound(itemLocation, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);

        // Spawn floating text
        Vector playerDirection = player.getLocation().getDirection();
        Vector forward = new Vector(playerDirection.getX(), 0, playerDirection.getZ());
        forward.normalize().multiply(1.5);
        DisplayText.spawnFloatingText(itemLocation.clone().add(forward), "§6+" + amount + "§l ⛄", 0.0, 30);
    }
}
