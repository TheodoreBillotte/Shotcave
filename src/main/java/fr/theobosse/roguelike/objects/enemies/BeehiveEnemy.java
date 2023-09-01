package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.lootcrates.LootCrate;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class BeehiveEnemy extends Enemy {
    public BeehiveEnemy(ConfigurationSection enemyConfig) {
        super(enemyConfig);
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner) {
        Entity entity = super.spawn(loc, game, isBoss, summoner);

        LootCrate beehive = LootCrate.getLootCrate("beehive");
        assert beehive != null;
        beehive.create(entity.getLocation());

        return entity;
    }
}
