package fr.theobosse.shotcave.objects.entities;

import fr.theobosse.shotcave.api.objects.entities.IGameAlly;
import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.exceptions.NotAGameEntityException;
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
