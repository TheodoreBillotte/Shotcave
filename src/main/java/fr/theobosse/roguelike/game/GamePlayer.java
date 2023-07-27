package fr.theobosse.roguelike.game;

import org.bukkit.entity.Player;

public class GamePlayer {

    public final Player player;
    public final Game game;

    public GamePlayer(Player player, Game game) {
        this.player = player;
        this.game = game;
    }

    public Game getGame() {
        return game;
    }

    public Player getPlayer() {
        return player;
    }
}
