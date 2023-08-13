package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.death.Corpse;
import fr.theobosse.roguelike.death.Death;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.PlayerUtil;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import javax.annotation.Nullable;

public class GamePlayer {

    public final OfflinePlayer player;
    public final Game game;
    public PlayerState state;
    public Corpse corpse;
    public boolean isGhost;

    public GamePlayer(Player player, Game game) {
        this.player = player;
        this.game = game;
        this.state = PlayerState.ALIVE;
        this.corpse = null;
    }

    public Game getGame() {
        return game;
    }

    public OfflinePlayer getPlayer() {
        return player;
    }

    public void onFaint() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        this.state = PlayerState.FAINTED;
        this.corpse = Death.onFaint(player);

        this.game.broadcast(Text.format("game.player-fainted", player.getDisplayName(), Death.FAINT_TIME_MILLIS / 1000));

        this.enableGhostMode();
    }

    public void onDeath() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        this.state = PlayerState.DEAD;
        this.corpse = null;

        enableGhostMode();

        player.hidePlayer(RogueLike.instance, player);
    }

    public void revive(@Nullable Player reviver, Location reviveLocation) {
        this.state = PlayerState.ALIVE;

        if (reviver != null)
//            game.broadcast("§a❤ §l" + player.getName() + " was revived by " + reviver.getName() + "!");
            game.broadcast(Text.format("game.player-revived", player.getName(), reviver.getName()));

        Player player = this.player.getPlayer();
        if (player == null) {
            DebugUtil.warning("GamePlayer.revive: attempt to revive offline player");
            return;
        }

        if (this.corpse != null) {
            player.getInventory().setContents(this.corpse.getInventory());
            this.corpse.cancel();
            this.corpse = null;
        }

        disableGhostMode();
        reset();
        refillHealth();
        player.teleport(reviveLocation);
    }

    public void refillHealth() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        player.setHealth(PlayerUtil.getPlayerMaxHeath(player));
    }

    public boolean isAlive() {
        return this.state == PlayerState.ALIVE;
    }

    public void reset() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        player.setWalkSpeed(0.2f);
        player.setInvisible(false);
        player.setGlowing(false);
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }

        isGhost = false;
    }

    public void enableGhostMode() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        player.setInvisible(true);
        player.setGlowing(false);

        isGhost = true;

        for (Entity entity: player.getWorld().getEntities()) {
            if (entity instanceof Mob mob && mob.getTarget() != null && mob.getTarget().getUniqueId() == player.getUniqueId())
                mob.setTarget(null);
        }
    }

    public void disableGhostMode() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        player.setInvisible(false);
        player.setGlowing(true);

        isGhost = false;
    }

    public void hideToAllPlayers() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.hidePlayer(RogueLike.instance, player);
        }
    }

    public void showToAllPlayers() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.showPlayer(RogueLike.instance, player);
        }
    }

    public boolean isGhost() {
        return this.isGhost;
    }

    public PlayerState getState() {
        return this.state;
    }
}
