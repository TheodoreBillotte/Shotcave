package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.gui.DisplayText;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import org.joml.Vector3d;

import java.util.List;


/**
 * Class that manages abstract Ammo (rather than individual items).
 */
public class Ammo {
    public static ItemStack getItem(int amount) {
        ItemStack itemStack = new ItemStack(Material.IRON_NUGGET);
        ItemMeta itemMeta = itemStack.getItemMeta();
        DataManager dataManager = new DataManager(itemStack);

        // CUSTOMIZE AMMO
        assert itemMeta != null;
        itemMeta.setDisplayName("§5Munitions §e(§a§l" + amount + "§e)");
        itemMeta.setLore(List.of("Permet de recharger les armes."));
        itemStack.setItemMeta(itemMeta);

        dataManager.set("type", PersistentDataType.STRING, "ammo");
        dataManager.set("amount", PersistentDataType.INTEGER, amount);

        return itemStack;
    }

    public static void spawnItem(Location location, int amount) {
        assert location.getWorld() != null;
        Item item = (Item) location.getWorld().dropItem(location, getItem(amount));
        item.setVelocity(new Vector(0, 0, 0));
        item.teleport(location);
        item.setGlowing(true);
        DisplayText.spawnFollowingText(item, new Vector3d(0, .5, 0), "§cAmount", (armorStand) -> {
            armorStand.setCustomName(String.format("§6" + amount + "§l ⛄", amount));
            if (!item.isDead()) {
                armorStand.remove();
            }
        });
    }

    public static void dropItem(Location location, int amount) {
        assert location.getWorld() != null;
        Item item = location.getWorld().dropItem(location, getItem(amount));
        item.setGlowing(true);
        DisplayText.spawnFollowingText(item, new Vector3d(0, .5, 0), "§cAmount", (armorStand) -> {
            armorStand.setCustomName(String.format("§6" + amount + "§l ⛄", amount));
        });
    }
}
