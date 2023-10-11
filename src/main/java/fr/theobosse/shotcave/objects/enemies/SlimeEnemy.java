package fr.theobosse.shotcave.objects.enemies;

import fr.theobosse.shotcave.api.game.IGame;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Slime;

public class SlimeEnemy extends Enemy {
    private final int slimeSize;

    public SlimeEnemy(ConfigurationSection config) {
        super(config);

        this.slimeSize = config.getInt("slime-size");
    }

    @Override
    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);
        if (!(entity instanceof Slime slime))
            return entity;

        slime.setSize(this.slimeSize);

        return slime;
    }
}