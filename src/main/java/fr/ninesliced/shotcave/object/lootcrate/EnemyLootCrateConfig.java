package fr.ninesliced.shotcave.object.lootcrate;

import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateOpenEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.GameMath;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class EnemyLootCrateConfig extends BlockLootCrateConfig {
    protected final IMobConfig enemyToSpawn;
    protected Vector2i spawnNumberRange;

    public EnemyLootCrateConfig(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);

        String enemyString = lootTableConfig.getString("enemy.id", "[null]");
        this.enemyToSpawn = MobConfigManager.getInstance().getMobConfig(enemyString);
        if (this.enemyToSpawn == null) {
            throw new IllegalStateException("EnemyLootCrate.<init>: enemy provided ('" + enemyString + "') is invalid");
        }

        this.spawnNumberRange = ConfigUtils.getRangeInt(lootTableConfig, "enemy.number", 1);
    }

    @Override
    public void open(ILootCrate lootcrate, IGameEntity opener, double damage, GameLootCrateOpenEvent.Cause cause, IWeaponObject weapon) {
//        super.open(lootcrate, opener, damage, cause, weapon);
//        IGame game = opener.getGame();
//
//        GameMath math = new GameMath(game);
//        int number = math.randInt(spawnNumberRange.x, spawnNumberRange.y);
//        for (int i = 0; i < number; i++) {
//            IGameConfigurableEntity spawned = this.spawnEnemy(lootcrate, opener, game);
//            if (spawned != null)
//                game.addEntity(spawned);
//        }
    }

    protected IGameConfigurableEntity spawnEnemy(Block block, IGameEntity crateOpener, IGame game) {
        return this.enemyToSpawn.spawn(block.getLocation().clone().add(0.5, 0.5, 0.5), game, crateOpener);
    }
}
