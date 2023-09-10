package fr.theobosse.roguelike.objects.enemies.effectcloud;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

public class HoneyPatch extends CustomEffectCloud {
    public HoneyPatch(ConfigurationSection config) {
        super(config);
    }

    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);

        if (!(entity instanceof BlockDisplay display))
            return entity;

        display.setBlock(Bukkit.createBlockData(Material.HONEY_BLOCK));
        Transformation transformation = display.getTransformation();
        DebugUtil.broadcast("T = " + transformation);
        display.setTransformation(
                new Transformation(
                        new Vector3f(-0.5f, -0.75f, -0.5f),
                        transformation.getLeftRotation(),
                        new Vector3f(1, 1, 1),
                        transformation.getRightRotation()
                )
        );

        return entity;
    }
}