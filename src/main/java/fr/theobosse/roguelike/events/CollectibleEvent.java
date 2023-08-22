package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class CollectibleEvent implements Listener {
    @EventHandler
    public void onPlayerPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;

        Player player = (Player)event.getEntity();

        // Check if player item is collectible
        ItemStack itemStack = event.getItem().getItemStack();

        DataManager itemDataManager = new DataManager(itemStack);

        if (Armor.isArmor(itemStack) && !itemDataManager.getBoolean("picked-up")){
            player.sendMessage("§aRare Drop : §e"+ itemStack.getItemMeta().getDisplayName());
            itemDataManager.setBoolean("picked-up", true);
        }

        if (!Collectible.isValidCollectible(itemStack))
            return;

        Collectible collectible = Collectible.getCollectible(itemDataManager.getString("collectible-id"));
        assert collectible != null;

        collectible.onPickup(event);
    }
}
