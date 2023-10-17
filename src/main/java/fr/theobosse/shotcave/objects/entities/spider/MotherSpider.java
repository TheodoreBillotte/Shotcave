package fr.theobosse.shotcave.objects.entities.spider;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.entities.custom_entities.ClimblessSpider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class MotherSpider extends MobConfig {
    public MotherSpider(ConfigurationSection config) {
        super(config);
    }

    @Override
    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity spider = ClimblessSpider.spawn(loc);
        assignProperties(spider, game, isBoss, summoner, isImportant);

        return spider;
    }
}
