package fr.theobosse.roguelike.objects.enemies.spider;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.enemies.custom_entities.ClimblessSpider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class MotherSpider extends Enemy {
    public MotherSpider(ConfigurationSection config) {
        super(config);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity spider = ClimblessSpider.spawn(loc);
        assignProperties(spider, game, isBoss, summoner, isImportant);

        return spider;
    }
}
