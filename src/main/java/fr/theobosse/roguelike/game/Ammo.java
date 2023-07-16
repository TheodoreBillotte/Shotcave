package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.ItemBuilder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import javax.xml.crypto.Data;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;


public class Ammo {

    public static ItemStack getItem(int amount) {
        ItemStack itemStack = new ItemStack(Material.IRON_NUGGET);
        ItemMeta itemMeta = itemStack.getItemMeta();
        DataManager dataManager = new DataManager(itemStack);

        // CUSTOMIZE AMMO
        itemMeta.setDisplayName("§5Munitions §e(§a§l" + amount + "§e)");
        itemMeta.setLore(Arrays.asList(" §e>> §6Clique droit sur l'arme que vous souhaitez recharger"));
        itemStack.setItemMeta(itemMeta);

        dataManager.set("type", PersistentDataType.STRING, "ammo");
        dataManager.set("amount", PersistentDataType.INTEGER, amount);

        return itemStack;
    }
}
