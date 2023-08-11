package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.death.Corpse;
import fr.theobosse.roguelike.death.Death;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.Objects;

public class GamePlayer {

    public final OfflinePlayer player;
    public final Game game;
    public String state;
    public Corpse corpse;

    public GamePlayer(Player player, Game game) {
        this.player = player;
        this.game = game;
        this.state = "alive";
        this.corpse = null;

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

    public void revive(Player reviver, Location reviveLocation) {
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

    public void reset() {
        Player player = this.player.getPlayer();
        if (player == null) return;
        player.setWalkSpeed(0.2f);
        player.setInvisible(false);
        player.setGlowing(false);
        for (PotionEffect effect: player.getActivePotionEffects()) {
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
