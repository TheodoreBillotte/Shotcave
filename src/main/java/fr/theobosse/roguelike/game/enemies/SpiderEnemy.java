package fr.theobosse.roguelike.game.enemies;

import fr.theobosse.roguelike.objects.Enemy;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.CaveSpider;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.potion.PotionEffectType;

public class SpiderEnemy extends Enemy {
    public SpiderEnemy(ConfigurationSection config) {
        super(config);

        if (!(
                this.getEntityType().equals(EntityType.SPIDER) || this.getEntityType().equals(EntityType.CAVE_SPIDER)
        )) {

        }
    }

    @Override
    public Entity spawn(Location loc) {
        Entity entity = super.spawn(loc);
        if (!(entity instanceof CaveSpider))
            return entity;
        CaveSpider spider = (CaveSpider) entity;
        spider.removePotionEffect(PotionEffectType.POISON);
        return spider;
    }
}
