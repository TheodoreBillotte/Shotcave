package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.objects.DamageReason;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class RunnableEnemy extends Enemy {
    public RunnableEnemy(ConfigurationSection config) {
        super(config);
    }

    public abstract void run(int deltaTimeTicks, Entity entity);

}
