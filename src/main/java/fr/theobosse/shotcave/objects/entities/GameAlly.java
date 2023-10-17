package fr.theobosse.shotcave.objects.entities;

import fr.theobosse.shotcave.api.entities.IGameAlly;
import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import org.bukkit.entity.Entity;

public class GameAlly extends GameLivingEntity implements IGameAlly {
    public GameAlly(Entity entity) throws NotAGameEntityException {
        super(entity);

        if (isEnemy())
            throw new NotAGameEntityException("Entity " + entity.getName() + " (" + entity.getType() + ") is not an ally");
    }

    @Override
    public int getLifespan() {
        return mobConfig.getLifespan();
    }

    @Override
    public IGamePlayer getOwner() {
        return null;
    }
}
