package fr.theobosse.shotcave.game.death;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.player.GamePlayerRevivingEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.PlayerState;
import fr.theobosse.shotcave.api.game.death.ICorpseRunnable;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import fr.theobosse.shotcave.ui.UIManager;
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

public class CorpseRunnable extends BukkitRunnable implements ICorpseRunnable {
    private final IGamePlayer faintedPlayer;
    private final UUID playerUUID;
    private final ArmorStand armorStand;
    private final ArmorStand progressBar;
    private final double deathTime;
    private final Location deathLocation;
    private final HashMap<IGamePlayer, Long> revivingPlayers;
    private final ItemStack[] inventory;

    private final IGame game;

    public CorpseRunnable(IGamePlayer player, ArmorStand armorStand, double deathTime, Location deathLocation) {
        this.faintedPlayer = player;
        this.game = player.getGame();
        this.playerUUID = player.getOfflinePlayer().getUniqueId();

        this.armorStand = armorStand;
        this.progressBar = DisplayText.spawnFloatingText(deathLocation.clone().add(0, -0.1, 0), " ");

        this.deathTime = deathTime;
        this.deathLocation = deathLocation;

        this.revivingPlayers = new HashMap<>();
        for (IGamePlayer onlinePlayer : game.getPlayers()) {
            this.revivingPlayers.put(onlinePlayer, -1L);
        }

        Player bukkitPlayer = player.getPlayer();

        if (bukkitPlayer == null) {
            this.inventory = new ItemStack[0];
            return;
        }

        this.inventory = bukkitPlayer.getInventory().getContents().clone();
        bukkitPlayer.getInventory().setContents(new ItemStack[0]);
    }

    public void stop() {
        this.armorStand.remove();
        this.progressBar.remove();
        this.cancel();
    }
    public double getTimeLeftMillis() {
        return CorpseSummoner.FAINT_TIME_MILLIS - (System.currentTimeMillis() - deathTime);
    }

    @Override
    public void run() {
        // Sanity checks
        if (faintedPlayer == null || faintedPlayer.getGame() == null) {
            this.stop();
            return;
        }

        double remainingTime = CorpseSummoner.FAINT_TIME_MILLIS - (System.currentTimeMillis() - deathTime);

        // Get nearby sneaking players
        ArrayList<IGamePlayer> nearbySneakingPlayers = new ArrayList<>();
        for (Entity entity : armorStand.getNearbyEntities(2, 1, 2)) {
            if (!(entity instanceof Player nearbyPlayer &&
                    nearbyPlayer.isSneaking() &&
                    !nearbyPlayer.getUniqueId().equals(playerUUID))
            ) continue;
            IGamePlayer gamePlayer = GameManager.getGamePlayer(nearbyPlayer);
            if (gamePlayer == null) continue;
            nearbySneakingPlayers.add(gamePlayer);
        }

        // Update crouch timers
        updateCrouchTimers(nearbySneakingPlayers);

        // Revive player after nearby player has crouched for long enough
        boolean hasPlayerReviving = false;
        double bestReviveProgress = Double.MAX_VALUE;
        String bestReviveProgressBar = "";
        IGamePlayer bestRevivePlayer = null;

        for (Map.Entry<IGamePlayer, Long> entry : this.revivingPlayers.entrySet()) {
            double playerReviveBeginning = entry.getValue();
            IGamePlayer reviver = entry.getKey();

            if (playerReviveBeginning != -1L && reviver != null && !reviver.isGhost()) {
                hasPlayerReviving = true;
                double reviveProgress = System.currentTimeMillis() - playerReviveBeginning;
                String reviveProgressBar = UIManager.getBar(reviveProgress, CorpseSummoner.REVIVE_TIME_MILLIS, 30);

                // Set title for reviver
                Player playerReviver = reviver.getPlayer();
                if (playerReviver == null) continue;
                playerReviver.sendTitle(Text.format("game.reviving", faintedPlayer.getOfflinePlayer().getName()), reviveProgressBar, 0, 10, 0);

                // Best reviver
                if (reviveProgress < bestReviveProgress) {
                    bestReviveProgress = reviveProgress;
                    bestReviveProgressBar = reviveProgressBar;
                    bestRevivePlayer = reviver;
                }

                // Revive fainted player
                if (reviveProgress >= CorpseSummoner.REVIVE_TIME_MILLIS) {
                    faintedPlayer.setState(PlayerState.ALIVE);
                    revivePlayer(reviver);
                    this.stop();
                    return;
                }
            }
        }

        // Set player state
        if (hasPlayerReviving) {
            faintedPlayer.setState(PlayerState.REVIVING);
        }
        else
            faintedPlayer.setState(PlayerState.FAINTED);

        this.armorStand.setCustomNameVisible(!hasPlayerReviving);

        // Set progress bar name tag
        setProgressNameTag(remainingTime, hasPlayerReviving, bestReviveProgressBar, bestRevivePlayer);

        // Call the reviving event
        if (hasPlayerReviving) {
            GamePlayerRevivingEvent event = new GamePlayerRevivingEvent(faintedPlayer, bestRevivePlayer, (long) remainingTime);
            Bukkit.getPluginManager().callEvent(event);
        }

        // Kill player after delay is over AND no player is reviving
        if (remainingTime < 0 && !hasPlayerReviving) {
            game.broadcast(Text.format("game.player-died", faintedPlayer.getOfflinePlayer().getName()));
            faintedPlayer.killPlayer();

            this.stop();
        }
    }

    public void revivePlayer(IGamePlayer reviver) {
        Player playerReviver = reviver.getPlayer();
        if (playerReviver == null) return;
        playerReviver.resetTitle();

        Player player = faintedPlayer.getPlayer();
        if (player == null) return;

        player.resetTitle();
        faintedPlayer.revive(reviver, deathLocation);
        faintedPlayer.setState(PlayerState.ALIVE);
    }

    private void updateCrouchTimers(ArrayList<IGamePlayer> nearbySneakingPlayers) {
        for (IGamePlayer gamePlayer : game.getPlayers()) {
            Player player = gamePlayer.getPlayer();
            if (player == null) continue;
            if (nearbySneakingPlayers.contains(gamePlayer)) {
                if (player.isSneaking()) {
                    // New reviving player
                    if (this.revivingPlayers.get(gamePlayer) == -1L)
                        this.revivingPlayers.put(gamePlayer, System.currentTimeMillis());
                } else {
                    // Remove non-sneaking player that is no longer sneaking
                    if (this.revivingPlayers.get(gamePlayer) != -1L)
                        this.revivingPlayers.put(gamePlayer, -1L);
                }
            } else {
                this.revivingPlayers.put(gamePlayer, -1L);
            }
        }
    }

    private void setProgressNameTag(double remainingTime, boolean hasPlayerReviving, String bestReviveProgressBar, IGamePlayer bestRevivePlayer) {
        if (hasPlayerReviving) {
            progressBar.setCustomName(Text.format(
                    "game.progress-nametag-reviving",
                    bestReviveProgressBar
            ));

            Player player = this.faintedPlayer.getPlayer();
            if (player == null) return;
            player.sendTitle(Text.format("game.reviving-you", bestRevivePlayer.getOfflinePlayer().getName()), bestReviveProgressBar, 0, 10, 0);

        } else {
            progressBar.setCustomName(
                    Text.format(
                            "game.progress-death-seconds",
                            String.format("%.2f", Math.max(0, remainingTime / 1000)),
                            UIManager.getBar(
                                    (int) Math.max(0, remainingTime * 5),
                                    (int) (CorpseSummoner.FAINT_TIME_MILLIS * 5),
                                    20,
                                    (remainingTime <= CorpseSummoner.FAINT_TIME_MILLIS * 0.2) ? "§c" : "§f"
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
