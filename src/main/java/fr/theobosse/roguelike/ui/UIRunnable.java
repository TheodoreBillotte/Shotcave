package fr.theobosse.roguelike.ui;

import com.mysql.cj.protocol.x.XMessage;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Debug;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

public class UIRunnable extends BukkitRunnable {
    private final long notificationTimeMillis = 3000;

    private HashMap<Player, Queue<Notification>> notifications;

    public UIRunnable() {
        super();

        this.notifications = new HashMap<>();
    }

    @Override
    public void run() {
        Collection<? extends Player> playerList = Bukkit.getServer().getOnlinePlayers();
        for (Player player : playerList) {
            GamePlayer gamePlayer = GameManager.getGamePlayer(player);
            // Being a ghost overwrites everything

            StringBuilder message = new StringBuilder();

            // Display weapon info
            showAmmoInXpBar(player, message);

            clearOldNotifications(player);
            Queue<Notification> queue = getNotifications(player);
            boolean separator = false;
            if (!queue.isEmpty())
                message.append(queue.peek().message());

//            for (Notification notification: queue) {
//                if (separator)
//                    message.append("§r · ");
//                message.append(message.message());
//                separator = true;
//            }

            // Print hotbar text
            player.spigot().sendMessage(
                    ChatMessageType.ACTION_BAR,
                    TextComponent.fromLegacyText(message.toString())
            );

            // Message overwrite for important actions
            if (gamePlayer != null && gamePlayer.isGhost()) {
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(Text.get("game.you-are-ghost")));
            }
            Game game = GameManager.getGame(player);

            Weapon weapon = Weapon.getWeapon(player);
            int ammo = Gun.getAmmo(player);
            if (ammo != -1) {
                if (ammo == 0) {
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(Text.get("game.ammo-none")));
                } else if (ammo <= Gun.LOW_AMMO_PERCENTAGE) {
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(Text.get("game.ammo-low")));
                }
            }

        }
    }

    private void clearOldNotifications(Player player) {
        Queue<Notification> queue = getNotifications(player);
        if (queue.isEmpty())
            return;

        long now = System.currentTimeMillis();
        Notification notif = queue.peek();
        while (!queue.isEmpty() && notif.startTime() + notif.duration() <= now) {
            queue.remove();
            notif = queue.peek();
        }
    }

    public void newNotification(Player player, String message) {
        if (!notifications.containsKey(player)) {
            initPlayerNotificationQueue(player);
        }

        Queue<Notification> queue = notifications.get(player);
        queue.add(new Notification(message, System.currentTimeMillis(), this.notificationTimeMillis));
    }

    private Queue<Notification> getNotifications(Player player) {
        if (!notifications.containsKey(player)) {
            initPlayerNotificationQueue(player);
        }
        return notifications.get(player);
    }

    private void initPlayerNotificationQueue(Player player) {
        notifications.put(player, new LinkedList<>());
    }

    private void showAmmoInXpBar(Player player, StringBuilder message) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        Weapon weapon          = Weapon.getWeapon(itemStack);
        DataManager weaponData = Weapon.getWeaponData(itemStack);
        if (weaponData != null && weapon instanceof Gun gun) {
            int ammo = weaponData.get("ammo", PersistentDataType.INTEGER);
            int maxAmmo = gun.getMaxAmmo();
            double ratio = ((double) ammo) / ((double) maxAmmo);

            player.setExp((float) ratio);
            player.setLevel(ammo);

            // For debugging
            if (player.getGameMode().equals(GameMode.CREATIVE)) {
                appendGunAmmoBar(message, weaponData, gun);
            }
        } else {
            player.setExp(0);
            player.setLevel(0);
        }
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
            if (((double) System.currentTimeMillis()) - weaponData.getDouble("last-collected-ammo-time") <= this.notificationTimeMillis) {
                message.append("§6(+" + weaponData.getInt("last-collected-ammo-amount") + ") ");
            }
        }
        message.append(UIManager.getBar(ammo, maxAmmo, Math.min(maxAmmo / 5, 30), color));
    }
    ///

}
