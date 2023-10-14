package fr.theobosse.shotcave.api.event.game;

import fr.theobosse.shotcave.game.Game;
import org.bukkit.event.Cancellable;

public class GameCreateEvent extends GameEvent implements Cancellable {

    private boolean cancelled = false;

    public GameCreateEvent(Game game) {
        super(game);
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}
