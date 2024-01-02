package fr.bytebroth.shotcave.object.entity;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.object.entity.IGameAlly;
import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;
import fr.bytebroth.shotcave.exception.NotAGameEntityException;
import org.bukkit.entity.Entity;

public class GameAlly extends GameLivingEntity implements IGameAlly {

    private IGamePlayer summoner = null;

    public GameAlly(Entity entity) throws NotAGameEntityException {
        super(entity);

        if (isEnemy())
            throw new NotAGameEntityException("Entity " + entity.getName() + " (" + entity.getType() + ") is not an ally");
    }

    public GameAlly(Entity entity, IGame game) throws NotAGameEntityException {
        super(entity, game);

        if (isEnemy())
            throw new NotAGameEntityException("Entity " + entity.getName() + " (" + entity.getType() + ") is not an ally");
    }

    @Override
    public IGamePlayer getSummoner() {
        return summoner;
    }

    @Override
    public void setSummoner(IGamePlayer summoner) {
        this.summoner = summoner;
    }
}
