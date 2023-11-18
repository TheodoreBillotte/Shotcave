package fr.theobosse.shotcave.objects.entities;

import fr.theobosse.shotcave.api.objects.entities.IGameEnemy;
import fr.theobosse.shotcave.exceptions.NotAGameEntityException;
import fr.theobosse.shotcave.exceptions.NotAnEnemyException;
import org.bukkit.entity.Entity;

public class GameEnemy extends GameLivingEntity implements IGameEnemy {
    public GameEnemy(Entity entity) throws NotAGameEntityException {
        super(entity);

        if (!isEnemy())
            throw new NotAnEnemyException("Entity " + entity.getName() + " (" + entity.getType() + ") is not an enemy");
    }
}
