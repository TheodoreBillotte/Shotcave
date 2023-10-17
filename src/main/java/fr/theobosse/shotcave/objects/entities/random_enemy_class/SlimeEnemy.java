package fr.theobosse.shotcave.objects.entities.random_enemy_class;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.configs.MobConfig;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Slime;

public class SlimeEnemy extends MobConfig {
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