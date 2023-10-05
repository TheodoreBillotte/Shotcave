package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Shulker;

public class ShulkerEnemy extends Enemy {
    private DyeColor dyeColor;

    public ShulkerEnemy(ConfigurationSection config) {
        super(config);

        try {
            this.dyeColor = DyeColor.valueOf(config.getString("shulker-color", "YELLOW"));
        } catch (Exception e) {
            this.dyeColor = DyeColor.YELLOW;
        }
    }

    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);
        if (!(entity instanceof Shulker shulker))
            return entity;

        shulker.setColor(this.dyeColor);

        DataManager data = new DataManager(shulker);

        return shulker;
    }
}
