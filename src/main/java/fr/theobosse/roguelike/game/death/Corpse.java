package fr.theobosse.roguelike.game.death;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.game.PlayerState;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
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
        this.runnable.stop();
    }

    public ItemStack[] getInventory() {
        return runnable.getInventory();
    }

    public double getTimeLeftMillis() {
        return this.runnable.getTimeLeftMillis();
    }
}

class CorpseRunnable extends BukkitRunnable {
    private final Player faintedPlayer;
    private final UUID playerUUID;
    private final ArmorStand armorStand;
    private final ArmorStand progressBar;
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
        this.progressBar = DisplayText.spawnFloatingText(deathLocation.clone().add(0, -0.1, 0), " ");

        this.deathTime = deathTime;
        this.deathLocation = deathLocation;

        this.inventory = player.getInventory().getContents().clone();
        player.getInventory().setContents(new ItemStack[0]);

        this.revivingPlayers = new HashMap<>();
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            this.revivingPlayers.put(onlinePlayer, -1L);
        }
    }

    public void stop() {
        this.armorStand.remove();
        this.progressBar.remove();
        this.cancel();
    }
    public double getTimeLeftMillis() {
        return Death.FAINT_TIME_MILLIS - (System.currentTimeMillis() - deathTime);
    }

    @Override
    public void run() {
        // Sanity checks
        GamePlayer faintedGamePlayer = GameManager.getGamePlayer(faintedPlayer);
        if (faintedGamePlayer == null) {
            this.stop();
            return;
        }
        if (game == null) {
            this.stop();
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
        updateCrouchTimers(nearbySneakingPlayers);

        // Revive player after nearby player has crouched for long enough
        boolean hasPlayerReviving = false;
        double bestReviveProgress = 999_999_999;
        String bestReviveProgressBar = "";
        Player bestRevivePlayer = null;
        for (Map.Entry<Player, Long> entry : this.revivingPlayers.entrySet()) {
            double playerReviveBeginning = entry.getValue();
            Player reviver = entry.getKey();
            GamePlayer reviverGamePlayer = GameManager.getGamePlayer(reviver);

            if (playerReviveBeginning != -1L && reviverGamePlayer != null && !reviverGamePlayer.isGhost()) {
                hasPlayerReviving = true;
                double reviveProgress = System.currentTimeMillis() - playerReviveBeginning;
                String reviveProgressBar = UIManager.getBar(reviveProgress, Death.REVIVE_TIME_MILLIS, 30);

                // Set title for reviver
                reviver.sendTitle(Text.format("game.reviving", faintedPlayer.getDisplayName()), reviveProgressBar, 0, 10, 0);

                // Best reviver
                if (reviveProgress < bestReviveProgress) {
                    bestReviveProgress = reviveProgress;
                    bestReviveProgressBar = reviveProgressBar;
                    bestRevivePlayer = reviver;
                }

                // Revive fainted player
                if (reviveProgress >= Death.REVIVE_TIME_MILLIS) {
                    faintedGamePlayer.state = PlayerState.ALIVE;
                    revivePlayer(faintedGamePlayer, reviver);
                    this.stop();
                    return;
                }
            }
        }

        // Set player state
        if (hasPlayerReviving)
            faintedGamePlayer.state = PlayerState.REVIVING;
        else
            faintedGamePlayer.state = PlayerState.FAINTED;

        this.armorStand.setCustomNameVisible(!hasPlayerReviving);

        // Set progress bar name tag
        setProgressNameTag(remainingTime, hasPlayerReviving, bestReviveProgressBar, bestRevivePlayer);

        // Kill player after delay is over AND no player is reviving
        if (remainingTime < 0 && !hasPlayerReviving) {
            game.broadcast(Text.format("game.player-died", faintedPlayer.getDisplayName()));
            faintedGamePlayer.onDeath();

            this.stop();
        }
    }

    private void revivePlayer(GamePlayer faintedGamePlayer, Player reviver) {
        reviver.resetTitle();
        faintedPlayer.resetTitle();
        faintedGamePlayer.revive(reviver, deathLocation);
        faintedGamePlayer.state = PlayerState.ALIVE;
    }

    private void updateCrouchTimers(ArrayList<Entity> nearbySneakingPlayers) {
        for (GamePlayer iGamePlayer : GameManager.getGame(faintedPlayer).getPlayers()) {
            Player iPlayer = iGamePlayer.getPlayer().getPlayer();
            if (iPlayer == null) continue;
            if (nearbySneakingPlayers.contains(iPlayer)) {
                if (iPlayer.isSneaking()) {
                    // New reviving player
                    if (this.revivingPlayers.get(iPlayer) == -1L) {
//                        game.broadcast(Text.format("game.player-reviving-other", iPlayer.getDisplayName(), faintedPlayer.getDisplayName()));
                        this.revivingPlayers.put(iPlayer, System.currentTimeMillis());
                    }
                } else {
                    // Remove non-sneaking player that is no longer sneaking
                    if (this.revivingPlayers.get(iPlayer) != -1L) {
                        this.revivingPlayers.put(iPlayer, -1L);
                    }
                }
            } else {
                this.revivingPlayers.put(iPlayer, -1L);
            }
        }
    }

    private void setProgressNameTag(double remainingTime, boolean hasPlayerReviving, String bestReviveProgressBar, Player bestRevivePlayer) {
        if (hasPlayerReviving) {
            progressBar.setCustomName(Text.format(
                    "game.progress-nametag-reviving",
                    bestReviveProgressBar
            ));
            faintedPlayer.sendTitle(Text.format("game.reviving-you", bestRevivePlayer.getDisplayName()), bestReviveProgressBar, 0, 10, 0);

        } else {
            progressBar.setCustomName(
                    Text.format(
                            "game.progress-death-seconds",
                            String.format("%.2f", Math.max(0, remainingTime / 1000)),
                            UIManager.getBar(
                                    (int) Math.max(0, remainingTime * 5),
                                    (int) (Death.FAINT_TIME_MILLIS * 5),
                                    20,
                                    (remainingTime <= Death.FAINT_TIME_MILLIS * 0.2) ? "§c" : "§f"
                            )
                    )
            );
        }
    }


    public ArmorStand getArmorStand() {
        return armorStand;
    }

    public ArmorStand getProgressBar() {
        return progressBar;
    }

    public ItemStack[] getInventory() {
        return inventory;
    }
}
