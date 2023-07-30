package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.death.Death;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class PlayerManager {
    // TODO: move all of this to GamePlayer
    private Location lastFaintLocation;

    public static void onFaint(Player player) {
        Death.onFaint(player);
    }

    public static void onDeath(Player player) {
        DataManager dataManager = new DataManager(player);
        dataManager.setString("state", "dead");

        enableGhostMode(player);

        player.hidePlayer(RogueLike.instance, player);
    }

    public static void revive(Player player, Player reviver, Location reviveLocation) {
        DataManager dataManager = new DataManager(player);
        dataManager.setString("state", "alive");

        disableGhostMode(player);
        PlayerManager.reset(player);

        player.setHealth(PlayerUtil.getPlayerMaxHeath(player));
        player.teleport(reviveLocation);
    }

    public static void reset(Player player) {
        player.setWalkSpeed(0.2f);
        player.setInvisible(false);

        disableGhostMode(player);
    }

    public static void enableGhostMode(Player player) {
        hideToAllPlayers(player);
        player.setInvisible(true);
        player.setGlowing(false);

        DataManager dataManager = new DataManager(player);
        dataManager.setBoolean("is-ghost", true);
    }

    public static void disableGhostMode(Player player) {
        showToAllPlayers(player);
        player.setInvisible(false);
        player.setGlowing(true);

        DataManager dataManager = new DataManager(player);
        dataManager.setBoolean("is-ghost", false);
    }

    public static void hideToAllPlayers(Player playerToHide) {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.hidePlayer(RogueLike.instance, playerToHide);
        }
    }

    public static void showToAllPlayers(Player playerToShow) {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.showPlayer(RogueLike.instance, playerToShow);
        }
    }

    public static boolean isGhost(Player player) {
        DataManager dataManager = new DataManager(player);
        return dataManager.containsBoolean("is-ghost") && dataManager.getBoolean("is-ghost");
    }
}
