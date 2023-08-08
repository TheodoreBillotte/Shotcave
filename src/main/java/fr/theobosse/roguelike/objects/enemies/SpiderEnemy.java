package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.custom_entities.ClimblessCaveSpider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class SpiderEnemy extends Enemy {
    public SpiderEnemy(ConfigurationSection config) {
        super(config);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, Player summoner) {
        Entity spider = ClimblessCaveSpider.spawn(loc);
        assignProperties(spider, game, isBoss, summoner);

        return spider;
    }
}
