package fr.ninesliced.shotcave.object.weapon;

import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class WeaponSlot {
    private static int antiStackingValue = 0;

    public static ItemStack getItem(int weaponSlot) {
        ItemStack is = new ItemStack(Material.GRAY_DYE);
        ItemMeta im = is.getItemMeta();
        if (im == null)
            return is;

        im.setDisplayName(Text.format("game.weapon-slot", weaponSlot + 1));
//        im.addEnchant(Enchantment.DURABILITY, 1, true);
        im.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        is.setItemMeta(im);

        DataContainer data = new DataContainer(is);
        data.setString("weapon-slot-value-to-prevent-stacking", String.valueOf(antiStackingValue));

        antiStackingValue++;

        return is;
    }

}
