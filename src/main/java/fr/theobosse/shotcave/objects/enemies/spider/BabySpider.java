package fr.theobosse.shotcave.objects.enemies.spider;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.objects.enemies.Enemy;
import fr.theobosse.shotcave.objects.enemies.custom_entities.ClimblessCaveSpider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class BabySpider extends Enemy {
    public BabySpider(ConfigurationSection config) {
        super(config);
    }

    @Override
    public Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity spider = ClimblessCaveSpider.spawn(loc);
        assignProperties(spider, game, isBoss, summoner, isImportant);

        return spider;
    }
}
