package fr.theobosse.shotcave.object.lootcrate;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;

public class BeehiveLootCrateConfig extends EnemyLootCrateConfig {
    public BeehiveLootCrateConfig(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);
    }

    @Override
    protected IGameConfigurableEntity spawnEnemy(Block block, IGameEntity crateOpener, IGame game) {
        IGameConfigurableEntity enemy = this.enemyToSpawn.spawn(block.getLocation().clone().add(0.5, 0.5, 0.5), game, crateOpener);
        if (!(enemy.getEntity() instanceof Bee bee))
            return enemy;

        if (crateOpener instanceof IGameLivingEntity living)
            bee.setTarget(living.getLivingEntity());
        return enemy;
    }
}
