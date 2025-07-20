package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ItemUtil {
    public static ItemStack ICON_STATUS_AVAILABLE = SkullCreator.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTcxNDQ5NTdjMmM1YmJmZTQ0N2Y0YjJkMzZhMjQ2ZWExYjAyM2RhNGNiZDFhYTJkYmJiMTVlOTQ5ODEyNDgifX19");
    public static ItemStack ICON_STATUS_FULL = SkullCreator.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGNiZjU1ODY4MzZiN2IzNDI5MzJlMWQyM2VmYzI0OTBjZjU5YzY5YWNjZjFlMDVlOWVkNTc2Y2FlZDhiNzg3NyJ9fX0=");
    public static ItemStack ICON_STATUS_IN_GAME = SkullCreator.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDg2ZGI0ODExNjJlZjE0NDE5MjUzNGU1MjkyYjRlNDgxZDlhNWM1OGJkOTRhYzc3YjE4ZDMzYmIzNDAyMSJ9fX0=");
    public static ItemStack ICON_PLUS = SkullCreator.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZWRmZmYxYjNjNWQ4NWZlM2NkZDU2NTY4NjliYWEwZWFkZTVlNTNhY2E5ZDU2MTQyNzY0OGNjNzJmNWUyNWE5In19fQ==");
    public static ItemStack ICON_PREV = renameItem(
            SkullCreator.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzdhZWU5YTc1YmYwZGY3ODk3MTgzMDE1Y2NhMGIyYTdkNzU1YzYzMzg4ZmYwMTc1MmQ1ZjQ0MTlmYzY0NSJ9fX0="),
            Text.get("ui.manual.prev")
    );
    public static ItemStack ICON_NEXT = renameItem(
            SkullCreator.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjgyYWQxYjljYjRkZDIxMjU5YzBkNzVhYTMxNWZmMzg5YzNjZWY3NTJiZTM5NDkzMzgxNjRiYWM4NGE5NmUifX19"),
            Text.get("ui.manual.next")
    );
    public static ItemStack ICON_BG_PRIMARY = renameItem(Material.ORANGE_STAINED_GLASS_PANE, "");
    public static ItemStack ICON_BG_BLANK = renameItem(Material.LIGHT_GRAY_STAINED_GLASS_PANE, "");
    public static ItemStack ICON_INVALID = new ItemStack(Material.BARRIER);


    public static ItemStack renameItem(Material material, int amount, String name) {
        return renameItem(new ItemStack(material, amount), name);
    }
    public static ItemStack renameItem(Material material, String name) {
        return renameItem(new ItemStack(material), name);
    }

    public static ItemStack renameItem(ItemStack itemStack, String name) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null)
            return itemStack;

        itemMeta.setDisplayName("§r" + name);
        itemStack.setItemMeta(itemMeta);

        itemMeta.setLore(new ArrayList<>());
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }

    public static ItemStack setItemLore(ItemStack itemStack, List<String> lore) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null)
            return itemStack;
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    };

    public static ItemStack setItemLore(ItemStack itemStack, String lore) {
        ArrayList<String> list = new ArrayList<>(1);
        list.add(lore);
        return setItemLore(itemStack, list);
    };
}
