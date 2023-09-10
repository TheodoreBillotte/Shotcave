package fr.theobosse.roguelike.objects.lootcrates;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.ConfigUtils;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.joml.Vector2i;

public class EnemyLootCrate extends BlockLootCrate {
    protected Enemy enemyToSpawn;
    protected Vector2i spawnNumberRange;

    public EnemyLootCrate(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);

        String enemyString = lootTableConfig.getString("enemy.id", "[null]");
        this.enemyToSpawn = Enemy.getEnemy(enemyString);
        if (this.enemyToSpawn == null) {
            throw new IllegalStateException("EnemyLootCrate.<init>: enemy provided ('" + enemyString + "') is invalid");
        }

        this.spawnNumberRange = ConfigUtils.getRange(lootTableConfig, "enemy.number", 1);
    }

    @Override
    public void open(Block block, LivingEntity opener) {
        super.open(block, opener);

        int number = GameMath.randint(spawnNumberRange.x, spawnNumberRange.y);
        for (int i = 0; i < number; i++) {
            Entity spawned = this.spawnEnemy(block, opener);
            Game game = GameManager.getGame(opener);
            if (spawned != null && game != null)
                game.addEntity(spawned);
        }
    }

    protected Entity spawnEnemy(Block block, LivingEntity crateOpener) {
        return this.enemyToSpawn.spawn(block.getLocation().clone().add(0.5, 0.5, 0.5)); // ADD GAME?
    }
}
