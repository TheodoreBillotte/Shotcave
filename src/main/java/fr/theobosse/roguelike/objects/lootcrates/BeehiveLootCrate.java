package fr.theobosse.roguelike.objects.lootcrates;

import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.ConfigUtils;
import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.joml.Vector2i;

public class BeehiveLootCrate extends EnemyLootCrate {
    public BeehiveLootCrate(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);
    }

    @Override
    protected Entity spawnEnemy(Block block, LivingEntity crateOpener) {
        Entity entity = this.enemyToSpawn.spawn(block.getLocation().clone().add(0.5, 0.5, 0.5));
        assert entity instanceof Bee;

        Bee bee = (Bee) entity;
        bee.setTarget(crateOpener);
        return bee;
    }
}
