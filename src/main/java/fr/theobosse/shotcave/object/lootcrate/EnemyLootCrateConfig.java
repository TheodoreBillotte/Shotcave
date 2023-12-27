package fr.theobosse.shotcave.object.lootcrate;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.GameMath;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class EnemyLootCrateConfig extends BlockLootCrateConfig {
    protected final IMobConfig enemyToSpawn;
    protected Vector2i spawnNumberRange;

    public EnemyLootCrateConfig(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);

        String enemyString = lootTableConfig.getString("enemy.id", "[null]");
        this.enemyToSpawn = MobConfigManager.getMobConfigStatic(enemyString);
        if (this.enemyToSpawn == null) {
            throw new IllegalStateException("EnemyLootCrate.<init>: enemy provided ('" + enemyString + "') is invalid");
        }

        this.spawnNumberRange = ConfigUtils.getRangeInt(lootTableConfig, "enemy.number", 1);
    }

    @Override
    public void open(Block block, IGameEntity opener) {
        super.open(block, opener);
        IGame game = opener.getGame();

        GameMath math = new GameMath(game);
        int number = math.randInt(spawnNumberRange.x, spawnNumberRange.y);
        for (int i = 0; i < number; i++) {
            IGameConfigurableEntity spawned = this.spawnEnemy(block, opener, game);
            if (spawned != null)
                game.addEntity(spawned);
        }
    }

    protected IGameConfigurableEntity spawnEnemy(Block block, IGameEntity crateOpener, IGame game) {
        return this.enemyToSpawn.spawn(block.getLocation().clone().add(0.5, 0.5, 0.5), game, crateOpener);
    }
}
