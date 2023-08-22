package fr.theobosse.roguelike.ui;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.translation.Text;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import javax.xml.crypto.Data;
import java.util.Collection;

public class UIManager extends BukkitRunnable {
    // TODO: finir PlayerUI pour avoir un système robuste d'UI (hashmap player -> UI ?)
    private final long notificationTime = 1500;

    public UIManager() {
        super();
    }

    public static String getBar(int value, int maxValue, int barSize) {
        return getBar(value, maxValue, barSize, "§f");
    }

    public static String getBar(int value, int maxValue, int barSize, String prefix) {
        return getBar(value, (double) maxValue, barSize, prefix);
    }

    public static String getBar(double value, double maxValue, int barSize) {
        return getBar(value, maxValue, barSize, "§f");
    }

    public static String getBar(double value, double maxValue, int barSize, String prefix) {
        double ratio = value / maxValue;
        int numBars = (int) Math.round(ratio * barSize);
        StringBuilder barStr = new StringBuilder(barSize);

        //barStr.append("[");
        for (int i = 1; i <= barSize; i++) {
            if (i <= numBars) {
                barStr.append(prefix).append("|");//"▊");
            } else {
                barStr.append("§0|");
            }
        }
        //barStr.append("§f]");
        return barStr.toString();
    }

    @Override
    public void run() {
        Collection<? extends Player> playerList = Bukkit.getServer().getOnlinePlayers();
        for (Player player : playerList) {
            GamePlayer gamePlayer = GameManager.getGamePlayer(player);
            if (gamePlayer != null && gamePlayer.isGhost()) {
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(Text.get("game.you-are-ghost")));
                continue;
            }

            StringBuilder message = new StringBuilder();
            boolean separator = false;

            // Display weapon info
            ItemStack itemStack = player.getInventory().getItemInMainHand();
            Weapon weapon          = Weapon.getWeapon(itemStack);
            DataManager weaponData = Weapon.getWeaponData(itemStack);
            if (weaponData != null && weapon instanceof Gun gun) {
                showAmmoInXpBar(player, gun, weaponData);

                appendGunAmmoBar(message, weaponData, gun);
                separator = true;
            }

            Game game = GameManager.getGame(player);
            if (game != null) {
                appendMoneyInfo(message, game, separator);
                separator = true;
            }

            // Print hotbar text
            player.spigot().sendMessage(
                    ChatMessageType.ACTION_BAR,
                    TextComponent.fromLegacyText(message.toString())
            );
        }
    }

    private void showAmmoInXpBar(Player player, Gun weapon, DataManager weaponData) {
        int ammo = weaponData.get("ammo", PersistentDataType.INTEGER);
        int maxAmmo = weapon.getMaxAmmo();
        double ratio = ((double) ammo) / ((double) maxAmmo);

        player.setExp((float) (ratio * 0.555555556)); // 0.555 = 10/18
        player.setLevel(ammo);
    }

    private void appendGunAmmoBar(StringBuilder message, DataManager weaponData, Gun gun) {
        int ammo = weaponData.get("ammo", PersistentDataType.INTEGER);
        int maxAmmo = gun.getMaxAmmo();
        double ratio = ((double) ammo) / ((double) maxAmmo);
        String color = (ratio <= Weapon.LOW_AMMO_PERCENTAGE) ? "§c" : "§f";
        message.append("§6⛄ §r§6");
        message.append(Text.get("ammo.name"));
        message.append(" " + color + ammo + " ");

        // Little "(+42)" text when ammo collected
        if (weaponData.containsDouble("last-collected-ammo-time") && weaponData.containsInt("last-collected-ammo-amount")) {
            if (((double) System.currentTimeMillis()) - weaponData.getDouble("last-collected-ammo-time") <= this.notificationTime) {
                message.append("§6(+" + weaponData.getInt("last-collected-ammo-amount") + ") ");
            }
        }
        message.append(getBar(ammo, maxAmmo, Math.min(maxAmmo / 5, 30), color));
    }

    private void appendMoneyInfo(StringBuilder message, Game game, boolean separator) {
        if (separator)
            message.append(" §r· ");
        message.append("§a♦ " + Text.get("money.name") + " §r" + game.getMoney());

        if (System.currentTimeMillis() - game.getLastCollectedMoneyTimeMillis() <= this.notificationTime) {
            message.append(" §2(+" + game.getLastCollectedMoneyAmount() + ")");
        }
    }
}
