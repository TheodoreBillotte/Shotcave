package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.death.Corpse;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class PlayerManager {
    private Location lastFaintLocation;

    public static void onFaint(Player player) {
        DebugUtil.sendToAllPlayers("§c§l" + player.getDisplayName() + " fainted!§r§c You have " +
                Corpse.FAINT_TIME /1000 + " seconds to revive them! §r[envoyé à tous les joueurs, " +
                "changer à juste joueurs ds partie]");

        DataManager dataManager = new DataManager(player);
        dataManager.setString("state", "fainted");

        player.setFlying(true);
        player.setAllowFlight(true);
        player.setInvisible(true);

        Corpse.spawn(player);
    }

    public static void onDeath(Player player) {
        DebugUtil.sendToAllPlayers("§c§l" + player.getDisplayName() + " died! §r[envoyé à tous les " +
                "joueurs, changer à juste joueurs ds partie]");

        DataManager dataManager = new DataManager(player);
        dataManager.setString("state", "dead");

        player.setFlying(true);
        player.setAllowFlight(true);
        player.setInvisible(true);
    }

    public static void revive(Player player, Player reviver, Location reviveLocation) {
        DebugUtil.sendToAllPlayers("§a§l" + player.getDisplayName() + " was revived! §r[envoyé à tous les " +
                "joueurs, changer à juste joueurs ds partie]");

        DataManager dataManager = new DataManager(player);
        dataManager.setString("state", "alive");

        PlayerManager.reset(player);

        player.setGameMode(GameMode.ADVENTURE);
        player.teleport(reviveLocation);
    }

    public static void reset(Player player) {
        player.setWalkSpeed(0.2f);
        player.setInvisible(false);
        player.setFlying(false);
        player.setAllowFlight(false);
    }

}
