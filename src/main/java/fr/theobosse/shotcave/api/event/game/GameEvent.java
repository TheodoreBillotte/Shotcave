package fr.theobosse.shotcave.api.event.game;

import fr.theobosse.shotcave.api.game.IGame;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class GameEvent extends Event {

    private final IGame game;

    public GameEvent(IGame game) {
        this.game = game;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return new HandlerList();
    }

    public IGame getGame() {
        return game;
    }
}
