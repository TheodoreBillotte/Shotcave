package fr.theobosse.roguelike.objects.enemies.effectcloud;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public class HoneyPatch extends CustomEffectCloud {
    public HoneyPatch(ConfigurationSection config) {
        super(config);
    }

    @NotNull
    @Override
    protected AreaEffectCloud spawnAreaEffectCloud(BlockDisplay display) {
        display.setBlock(Bukkit.createBlockData(Material.HONEY_BLOCK));
        Transformation transformation = display.getTransformation();
        display.setTransformation(
                new Transformation(
                        new Vector3f(-0.5f, -0.75f, -0.5f),
                        transformation.getLeftRotation(),
                        new Vector3f(1, 1, 1),
                        transformation.getRightRotation()
                )
        );

        return super.spawnAreaEffectCloud(display);
    }
}
