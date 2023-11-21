package fr.theobosse.shotcave.object.entity;

import fr.theobosse.shotcave.api.objects.entities.IGameEnemy;
import fr.theobosse.shotcave.exception.NotAGameEntityException;
import fr.theobosse.shotcave.exception.NotAnEnemyException;
import org.bukkit.entity.Entity;

public class GameEnemy extends GameLivingEntity implements IGameEnemy {
    public GameEnemy(Entity entity) throws NotAGameEntityException {
        super(entity);

        if (!isEnemy())
            throw new NotAnEnemyException("Entity " + entity.getName() + " (" + entity.getType() + ") is not an enemy");
    }
}
