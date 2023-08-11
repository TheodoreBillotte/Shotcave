package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.death.Corpse;
import fr.theobosse.roguelike.death.Death;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import javax.annotation.Nullable;

public class GamePlayer {

    public final OfflinePlayer player;
    public final Game game;
    public String state;
    public Corpse corpse;
    private DataManager dataManager;

    public GamePlayer(Player player, Game game) {
        this.player = player;
        this.game = game;
        this.state = "alive";
        this.corpse = null;
        this.dataManager = new DataManager(player);

        DataManager dataManager = new DataManager(player);
        dataManager.setString("state", "alive");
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
        this.state = "fainted";
        this.corpse = Death.onFaint(player);
    }

    public void onDeath() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        this.state = "dead";
        this.corpse = null;
        DataManager dataManager = new DataManager(player);
        dataManager.setString("state", "dead");

        enableGhostMode();

        player.hidePlayer(RogueLike.instance, player);
    }

    public void revive(@Nullable Player reviver, Location reviveLocation) {
        this.state = "alive";
        this.corpse = null;

        disableGhostMode();
        reset();

        refillHealth();
        Player player = this.player.getPlayer();
        if (player == null) return;
        player.teleport(reviveLocation);
    }

    public void refillHealth() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        player.setHealth(PlayerUtil.getPlayerMaxHeath(player));
    }

    public boolean isAlive() {
        return this.state.equals("alive");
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

        DataManager dataManager = new DataManager(player);
        dataManager.setBoolean("is-ghost", false);
    }

    public void enableGhostMode() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        player.setInvisible(true);
        player.setGlowing(false);

        DataManager dataManager = new DataManager(player);
        dataManager.setBoolean("is-ghost", true);

        for (Entity entity: player.getWorld().getEntities()) {
            if (entity instanceof Mob mob && mob.getTarget() == player)
                mob.setTarget(null);
        }
    }

    public void disableGhostMode() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        player.setInvisible(false);
        player.setGlowing(true);

        DataManager dataManager = new DataManager(player);
        dataManager.setBoolean("is-ghost", false);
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
        Player player = this.player.getPlayer();
        if (player == null) return false;
        DataManager dataManager = new DataManager(player);
        return dataManager.containsBoolean("is-ghost") && dataManager.getBoolean("is-ghost");
    }

    public String getState() {
        return this.state;
//        DataManager dataManager = new DataManager(player);
//        if (!dataManager.containsString("state"))
//            return "";
//        return dataManager.getString("state");
    }
}
