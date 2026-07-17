package fr.ninesliced.shotcave.game.death;

import fr.ninesliced.shotcave.api.event.player.GamePlayerRevivingEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.PlayerState;
import fr.ninesliced.shotcave.api.game.death.ICorpseRunnable;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.FloatingDisplay;
import fr.ninesliced.shotcave.ui.UIManager;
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
    private final long faintDuration;
    private final Location deathLocation;
    private final HashMap<IGamePlayer, Long> revivingPlayers;
    private final ItemStack[] inventory;
    private final IGameLivingEntity killer;

    private final IGame game;
    private boolean stopped;

    public CorpseRunnable(IGamePlayer player, IGameLivingEntity killer, ArmorStand armorStand, double deathTime, long faintDuration, Location deathLocation) {
        this.faintedPlayer = player;
        this.game = player.getGame();
        this.stopped = false;
        this.playerUUID = player.getOfflinePlayer().getUniqueId();
        this.killer = killer;

        this.armorStand = armorStand;
        this.progressBar = FloatingDisplay.spawnFloatingText(deathLocation.clone().add(0, -0.1, 0), " ");

        this.deathTime = deathTime;
        this.deathLocation = deathLocation;
        this.faintDuration = faintDuration;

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
        if (this.stopped)
            return;
        this.stopped = true;

        this.armorStand.remove();
        this.progressBar.remove();
        this.cancel();
    }
    public double getTimeLeftMillis() {
        return this.faintDuration - (System.currentTimeMillis() - deathTime);
    }

    @Override
    public void run() {
        if (this.stopped)
            return;

        // Sanity checks
        if (faintedPlayer == null || faintedPlayer.getGame() == null) {
            this.stop();
            return;
        }

        double remainingTime = getTimeLeftMillis();

        // Get nearby sneaking players
        ArrayList<IGamePlayer> nearbySneakingPlayers = new ArrayList<>();
        for (Entity entity : armorStand.getNearbyEntities(2, 1, 2)) {
            if (!(entity instanceof Player nearbyPlayer &&
                    nearbyPlayer.isSneaking() &&
                    !nearbyPlayer.getUniqueId().equals(playerUUID))
            ) continue;
            IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(nearbyPlayer);
            if (gamePlayer == null || gamePlayer.getGame() != game || !gamePlayer.isAlive())
                continue;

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

            if (playerReviveBeginning != -1L && reviver != null && reviver.isAlive()) {
                double reviveProgress = System.currentTimeMillis() - playerReviveBeginning;
                String reviveProgressBar = UIManager.getBar(reviveProgress, getReviveTimeMillis(reviver), 30);

                // Set title for reviver
                Player playerReviver = reviver.getPlayer();
                if (playerReviver == null) {
                    entry.setValue(-1L);
                    continue;
                }
                hasPlayerReviving = true;
                playerReviver.sendTitle(
                    reviveProgressBar,
                    Text.format(
                        "game.reviving", faintedPlayer.getOfflinePlayer().getName()
                    ),
                    0, 10, 0
                );

                // Best reviver
                if (reviveProgress < bestReviveProgress) {
                    bestReviveProgress = reviveProgress;
                    bestReviveProgressBar = reviveProgressBar;
                    bestRevivePlayer = reviver;
                }

                // Revive fainted player
                if (reviveProgress >= getReviveTimeMillis(reviver)) {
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
            faintedPlayer.killPlayer(this.killer);

            this.stop();
        }
    }

    private double getReviveTimeMillis(IGamePlayer reviver) {
        return CorpseSummoner.DEF_REVIVE_TIME_MILLIS * (1 - ArmorManager.getInstance().getReviveReduction(reviver));
    }

    public void revivePlayer(IGamePlayer reviver) {
        Player playerReviver = reviver.getPlayer();
        if (playerReviver == null) return;
        playerReviver.resetTitle();

        Player player = faintedPlayer.getPlayer();
        if (player == null) return;

        player.resetTitle();
        faintedPlayer.revive(reviver, deathLocation);
    }

    private void updateCrouchTimers(ArrayList<IGamePlayer> nearbySneakingPlayers) {
        for (IGamePlayer gamePlayer : game.getPlayers()) {
            Player player = gamePlayer.getPlayer();
            if (player == null) continue;
            if (nearbySneakingPlayers.contains(gamePlayer)) {
                if (player.isSneaking()) {
                    // New reviving player
                    if (this.revivingPlayers.getOrDefault(gamePlayer, -1L) == -1L)
                        this.revivingPlayers.put(gamePlayer, System.currentTimeMillis());
                } else {
                    // Remove non-sneaking player that is no longer sneaking
                    if (this.revivingPlayers.getOrDefault(gamePlayer, -1L) != -1L)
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
            player.sendTitle(
                bestReviveProgressBar,
                Text.format(
                    "game.reviving-you", bestRevivePlayer.getOfflinePlayer().getName()
                ), 0, 10, 0
            );

        } else {
            progressBar.setCustomName(
                Text.format(
                    "game.progress-death-seconds",
                    String.format("%.1f", Math.max(0, remainingTime / 1000)),
                    UIManager.getBar(
                        Math.max(0, remainingTime),
                        this.faintDuration,
                        20,
                        (remainingTime <= this.faintDuration * 0.2) ? "§c" : "§f"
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
