package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Slime;

public class SlimeEnemy extends Enemy {
    private int slimeSize;

    public SlimeEnemy(ConfigurationSection config) {
        super(config);

        this.slimeSize = config.getInt("slime-size");
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);
        if (!(entity instanceof Slime slime))
            return entity;

        slime.setSize(this.slimeSize);

        return slime;
    }
}