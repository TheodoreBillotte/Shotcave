package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.GameRunnableObject;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

public abstract class RunnableEnemy extends Enemy {
    boolean isRunning;

    public RunnableEnemy(ConfigurationSection config) {
        super(config);
        this.isRunning = true;
    }

    public abstract void run(int deltaTimeTicks, Game game, Entity entity);
}
