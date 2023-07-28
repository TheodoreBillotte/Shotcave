package fr.theobosse.roguelike.game;

import org.bukkit.scheduler.BukkitRunnable;

public class GameRunnable extends BukkitRunnable {

    private final Game game;
    private boolean justCleared;

    public GameRunnable(Game game) {
        this.game = game;
        this.justCleared = false;
    }

    @Override
    public void run() {
        game.getMobs().removeIf(e -> e == null || e.isDead() || !e.isValid());
        game.getPlayers().forEach(gamePlayer -> gamePlayer.getPlayer().setLevel(game.getMobs().size()));

        if (game.getPlayers().isEmpty()) {
            game.end();
            return;
        }

        if (justCleared && !game.getMobs().isEmpty()) {
            justCleared = false;
            return;
        }

        if (game.getMobs().isEmpty() && !justCleared) {
            game.levelCleared();
            justCleared = true;
        }
    }
}
