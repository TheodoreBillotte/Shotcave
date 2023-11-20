package fr.theobosse.shotcave.objects.lootcrates;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.GameMath;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.joml.Vector2i;

public class EnemyLootCrate extends BlockLootCrate {
    protected final IMobConfig enemyToSpawn;
    protected Vector2i spawnNumberRange;

    public EnemyLootCrate(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);

        String enemyString = lootTableConfig.getString("enemy.id", "[null]");
        this.enemyToSpawn = MobConfigManager.getConfigEntityStatic(enemyString);
        if (this.enemyToSpawn == null) {
            throw new IllegalStateException("EnemyLootCrate.<init>: enemy provided ('" + enemyString + "') is invalid");
        }

        this.spawnNumberRange = ConfigUtils.getRange(lootTableConfig, "enemy.number", 1);
    }

    @Override
    public void open(Block block, LivingEntity opener) {
        super.open(block, opener);
        IGame game = ShotcaveGameManager.getGameStatic(opener);

        if (game == null)
            return;

        GameMath math = new GameMath(game);
        int number = math.randint(spawnNumberRange.x, spawnNumberRange.y);
        for (int i = 0; i < number; i++) {
            IGameEntity spawned = this.spawnEnemy(block, opener, game);
            if (spawned != null)
                game.addEntity(spawned.getEntity());
        }
    }

    protected IGameEntity spawnEnemy(Block block, LivingEntity crateOpener, IGame game) {
        return this.enemyToSpawn.spawn(block.getLocation().clone().add(0.5, 0.5, 0.5), game, crateOpener); // ADD GAME?
    }
}
