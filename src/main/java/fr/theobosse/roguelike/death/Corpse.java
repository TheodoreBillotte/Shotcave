package fr.theobosse.roguelike.death;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Corpse {
    private final CorpseRunnable runnable;

    public Corpse(Player player, ArmorStand armorStand, double deathTime, Location deathLocation) {
        this.runnable = new CorpseRunnable(player, armorStand, deathTime, deathLocation);
        this.runnable.runTaskTimer(RogueLike.instance, 0, 1);
    }

    public void cancel() {
        this.runnable.getArmorStand().remove();
        this.runnable.cancel();
    }
}

class CorpseRunnable extends BukkitRunnable {
    private final Player faintedPlayer;
    private final UUID playerUUID;
    private final ArmorStand armorStand;
    private final double deathTime;
    private final Location deathLocation;
    private final HashMap<Player, Long> revivingPlayers;
    private final ItemStack[] inventory;

    private final Game game;

    public CorpseRunnable(Player player, ArmorStand armorStand, double deathTime, Location deathLocation) {
        this.faintedPlayer = player;
        this.game = GameManager.getGame(player);
        this.playerUUID = player.getUniqueId();
        this.armorStand = armorStand;
        this.deathTime = deathTime;
        this.deathLocation = deathLocation;

        this.inventory = player.getInventory().getContents().clone();
        player.getInventory().setContents(new ItemStack[0]);

        this.revivingPlayers = new HashMap<>();
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            this.revivingPlayers.put(onlinePlayer, -1L);
        }
    }

    @Override
    public void run() {
        GamePlayer gamePlayer = GameManager.getGamePlayer(faintedPlayer);
        if (gamePlayer == null) {
            armorStand.remove();
            this.cancel();
            return;
        }
        if (game == null) {
            armorStand.remove();
            this.cancel();
            return;
        }

        double remainingTime = Death.FAINT_TIME_MILLIS - (System.currentTimeMillis() - deathTime);

        // Get nearby sneaking players
        ArrayList<Entity> nearbySneakingPlayers = new ArrayList<>();
        for (Entity entity : armorStand.getNearbyEntities(1, 1, 2)) {
            if (entity instanceof Player nearbyPlayer && nearbyPlayer.isSneaking() &&
                    !nearbyPlayer.getUniqueId().equals(playerUUID)) {
                nearbySneakingPlayers.add(nearbyPlayer);
            }
        }

        // Update crouch timers
        for (GamePlayer iGamePlayer : GameManager.getGame(faintedPlayer).getPlayers()) {
            Player iPlayer = iGamePlayer.getPlayer().getPlayer();
            if (iPlayer == null) continue;
            if (nearbySneakingPlayers.contains(iPlayer)) {
                if (iPlayer.isSneaking()) {
                    // New sneaking player
                    if (this.revivingPlayers.get(iPlayer) == -1L) {
                        game.broadcast("§6❤ " + iPlayer.getDisplayName() + " is reviving " + faintedPlayer.getDisplayName() + "...");
                        this.revivingPlayers.put(iPlayer, System.currentTimeMillis());
                    }
                } else {
                    // Remove non-sneaking player marked as sneaking
                    if (this.revivingPlayers.get(iPlayer) != -1L)
                        this.revivingPlayers.put(iPlayer, -1L);
                }
            } else {
                this.revivingPlayers.put(iPlayer, -1L);
            }
        }

        // Revive player after nearby player has crouched for long enough
        for (Map.Entry<Player, Long> entry : this.revivingPlayers.entrySet()) {
            double playerReviveBeginning = entry.getValue();
            Player reviver = entry.getKey();
            GamePlayer reviverGamePlayer = GameManager.getGamePlayer(reviver);

            if (playerReviveBeginning != -1L && reviverGamePlayer != null && !reviverGamePlayer.isGhost()) {
                double progress = System.currentTimeMillis() - playerReviveBeginning;
                String progressBar = UIManager.getBar(progress, Death.REVIVE_TIME_MILLIS, 30);
                reviver.sendTitle("Reviving " + faintedPlayer.getDisplayName() + "...", progressBar, 0, 10, 0);
                faintedPlayer.sendTitle(reviver.getDisplayName() + " is reviving you...", progressBar, 0, 10, 0);

                // Revive player
                if (progress >= Death.REVIVE_TIME_MILLIS) {
                    reviver.resetTitle();
                    game.broadcast("§a❤ §l" + faintedPlayer.getDisplayName() + " was revived by " + reviver.getDisplayName() + "!");

                    gamePlayer.revive(reviver, deathLocation);
                    faintedPlayer.getInventory().setContents(inventory);
                    armorStand.remove();
                    this.cancel();
                }
            }
        }

        // Modify armor stand custom name
        armorStand.setCustomName("⌚ " + String.format("%.2f", remainingTime / 1000) + " s " +
                UIManager.getBar((int) (remainingTime * 5), (int) (Death.FAINT_TIME_MILLIS * 5), 20,
                        (remainingTime <= Death.FAINT_TIME_MILLIS * 0.2) ? "§c" : "§f")
        );

        // Remove corpse after delay is over
        if (remainingTime < 0) {
            armorStand.remove();
            game.broadcast("§c☠§l " + faintedPlayer.getDisplayName() + " died!");
            gamePlayer.onDeath();
            this.cancel();
        }
    }

    public ArmorStand getArmorStand() {
        return armorStand;
    }
}
