package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.game.Game;
import org.bukkit.entity.Entity;

public interface GameRunnableObject {
    void run(int deltaTimeTicks, Game game);
    boolean isRunning();
}
