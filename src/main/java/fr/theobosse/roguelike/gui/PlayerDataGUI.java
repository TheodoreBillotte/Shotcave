package fr.theobosse.roguelike.gui;

import fr.theobosse.roguelike.game.Weapon;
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
        for (Player player: playerList) {
            ItemStack itemStack = player.getInventory().getItemInMainHand();
            DataManager dataManager = Weapon.getWeaponData(itemStack);
            if (dataManager == null)
                continue;

            int ammo = dataManager.get("ammo", PersistentDataType.INTEGER);
            Weapon weapon = Weapon.getWeapon(itemStack);
            if (weapon == null)
                continue;

            player.spigot().sendMessage(
                    ChatMessageType.ACTION_BAR,
                    TextComponent.fromLegacyText(
                            "§4§l⛄ Ammo: §r" + ammo + "/" + weapon.getMaxAmmo()
                    )
            );
        }
    }
}
