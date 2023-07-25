package fr.theobosse.roguelike.ui;

import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collection;

public class PlayerDataGUI extends BukkitRunnable {
    @Override
    public void run() {
        Collection<? extends Player> playerList = Bukkit.getServer().getOnlinePlayers();
        for (Player player : playerList) {
            ItemStack itemStack = player.getInventory().getItemInMainHand();
            DataManager dataManager = Weapon.getWeaponData(itemStack);
            Weapon weapon = Weapon.getWeapon(itemStack);

            // Remove all hotbar text if non-applicable item held in hand
            if (dataManager == null || !(weapon instanceof Gun gun)) {
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(""));
                continue;
            }

            int ammo = dataManager.get("ammo", PersistentDataType.INTEGER);
            int maxAmmo = gun.getMaxAmmo();
            double ratio = ((double) ammo) / ((double) maxAmmo);
            String prefix = (ratio <= Weapon.LOW_AMMO_PERCENTAGE) ? "§c" : "§f";

            // Print hotbar text
            player.spigot().sendMessage(
                    ChatMessageType.ACTION_BAR,
                    TextComponent.fromLegacyText(
                            "§6§l⛄ §r" + prefix + ammo + " " + getBar(ammo, maxAmmo, maxAmmo / 5, prefix)
                    )
            );
        }
    }

    private String getBar(int value, int maxValue, int barSize) {
        return getBar(value, maxValue, barSize, "§f");
    }

    private String getBar(int value, int maxValue, int barSize, String prefix) {
        double ratio = ((double) value) / ((double) maxValue);
        int numBars = (int) Math.round(ratio * barSize);
        StringBuilder barStr = new StringBuilder(barSize);

        //barStr.append("[");
        for (int i=1; i <= barSize; i++) {
            if (i <= numBars) {
                barStr.append(prefix).append("|");//"▊");
            } else {
                barStr.append("§0|");
            }
        }
        //barStr.append("§f]");
        return barStr.toString();
    }
}
