package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.custom_entities.ClimblessSpider;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class BeeEnemy extends Enemy {
    public BeeEnemy(ConfigurationSection enemyConfig) {
        super(enemyConfig);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);
        assert entity instanceof Bee;
        Bee bee = (Bee) entity;

        DataManager dataManager = new DataManager(bee);
        bee.setAnger(1000);

        return bee;
    }
}
