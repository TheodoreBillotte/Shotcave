package fr.theobosse.shotcave.objects.entities;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.configs.MobConfig;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

public abstract class RunnableEnemy extends MobConfig {
    boolean isRunning;

    public RunnableEnemy(ConfigurationSection config) {
        super(config);
        this.isRunning = true;
    }

    public abstract void run(int deltaTimeTicks, IGame game, Entity entity);
}
