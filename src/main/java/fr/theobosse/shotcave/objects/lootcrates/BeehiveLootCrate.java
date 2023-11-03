package fr.theobosse.shotcave.objects.lootcrates;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.game.IGame;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.entity.LivingEntity;

public class BeehiveLootCrate extends EnemyLootCrate {
    public BeehiveLootCrate(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);
    }

    @Override
    protected IGameEntity spawnEnemy(Block block, LivingEntity crateOpener, IGame game) {
        IGameEntity enemy = this.enemyToSpawn.spawn(block.getLocation().clone().add(0.5, 0.5, 0.5), game, crateOpener);
        if (!(enemy.getEntity() instanceof Bee bee))
            return enemy;

        bee.setTarget(crateOpener);
        return enemy;
    }
}
