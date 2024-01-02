package fr.bytebroth.shotcave.object.entity;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.object.entity.IGameEnemy;
import fr.bytebroth.shotcave.exception.NotAGameEntityException;
import fr.bytebroth.shotcave.exception.NotAnEnemyException;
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
