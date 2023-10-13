package fr.theobosse.shotcave.game;

import fr.theobosse.shotcave.api.game.IGameDifficulty;
import org.bukkit.configuration.ConfigurationSection;

public class GameDifficulty implements IGameDifficulty {
    private final double healthMultiplier;
    private final double damageMultiplier;
    private final double speedMultiplier;

    public GameDifficulty(ConfigurationSection section) {
        if (section == null) {
            this.healthMultiplier = 1.0;
            this.damageMultiplier = 1.0;
            this.speedMultiplier = 1.0;
            return;
        }
        this.healthMultiplier = section.getDouble("health-multiplier", 0.0);
        this.damageMultiplier = section.getDouble("damage-multiplier", 0.0);
        this.speedMultiplier = section.getDouble("speed-multiplier", 0.0);
    }

    public double getDamageMultiplier() {
        return damageMultiplier;
    }

    public double getHealthMultiplier() {
        return healthMultiplier;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }
}
