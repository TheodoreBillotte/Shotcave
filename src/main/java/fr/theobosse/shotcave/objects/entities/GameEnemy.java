package fr.theobosse.shotcave.objects.entities;

import fr.theobosse.shotcave.api.entities.IGameEnemy;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.errors.NotAnEnemyException;
import org.bukkit.entity.Entity;

public class GameEnemy extends GameLivingEntity implements IGameEnemy {
    public GameEnemy(Entity entity) throws NotAGameEntityException {
        super(entity);

        if (!isEnemy())
            throw new NotAnEnemyException("Entity " + entity.getName() + " (" + entity.getType() + ") is not an enemy");
    }

    @Override
    public IGameEnemy getEnemyDeathSpawn() {
        return null;
    }

    @Override
    public int getMinEnemyDeathSpawn() {
        return 0;
    }

    @Override
    public int getMaxEnemyDeathSpawn() {
        return 0;
    }

    @Override
    public boolean doDeathSpawn() {
        return false;
    }

    @Override
    public double getRange() {
        return 0;
    }

    @Override
    public double getHeadSize() {
        return 0;
    }

    @Override
    public boolean requiresHeadshot() {
        return false;
    }
}
