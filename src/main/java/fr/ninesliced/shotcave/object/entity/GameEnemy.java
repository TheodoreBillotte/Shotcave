package fr.ninesliced.shotcave.object.entity;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEnemy;
import fr.ninesliced.shotcave.exception.NotAGameEntityException;
import fr.ninesliced.shotcave.exception.NotAnEnemyException;
import org.bukkit.entity.Entity;

public class GameEnemy extends GameLivingEntity implements IGameEnemy {
    public GameEnemy(Entity entity) throws NotAGameEntityException {
        super(entity);

        if (!isEnemy())
            throw new NotAnEnemyException("Entity " + entity.getName() + " (" + entity.getType() + ") is not an enemy");
    }

    public GameEnemy(Entity entity, IGame game) throws NotAGameEntityException {
        super(entity, game);

        if (!isEnemy())
            throw new NotAnEnemyException("Entity " + entity.getName() + " (" + entity.getType() + ") is not an enemy");
    }
}
