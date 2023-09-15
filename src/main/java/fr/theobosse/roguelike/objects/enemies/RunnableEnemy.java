package fr.theobosse.roguelike.objects.enemies;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

public abstract class RunnableEnemy extends Enemy {
    public RunnableEnemy(ConfigurationSection config) {
        super(config);
    }

    public abstract void run(int deltaTimeTicks, Entity entity);

}
