package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.translation.Text;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class WeaponSlot {

    public static ItemStack getItem(int weaponSlot) {
        ItemStack is = new ItemStack(Material.GRAY_DYE);
        ItemMeta im = is.getItemMeta();
        if (im == null)
            return is;

        im.setDisplayName(Text.format("game.weapon-slot", weaponSlot + 1));
//        im.addEnchant(Enchantment.DURABILITY, 1, true);
        im.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        is.setItemMeta(im);
        return is;
    }

}
