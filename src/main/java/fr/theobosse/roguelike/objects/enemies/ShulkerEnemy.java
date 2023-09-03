package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;

public class ShulkerEnemy extends Enemy {
    public ShulkerEnemy(ConfigurationSection config) {
        super(config);
    }
    @Override
    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);
        if (!(entity instanceof Shulker shulker))
            return entity;

        shulker.setColor(DyeColor.YELLOW);

        DataManager data = new DataManager(shulker);

        return shulker;
    }
}
